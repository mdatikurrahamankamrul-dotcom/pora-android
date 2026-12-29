package com.example.feature.reader

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.TextbookRepository
import com.example.domain.model.BookmarkItem
import com.example.domain.model.Textbook
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

data class PdfReaderUiState(
    val book: Textbook? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val currentPage: Int = 0,
    val totalPages: Int = 0,
    val renderedBitmap: Bitmap? = null,
    val zoomScale: Float = 1f,
    val isNightMode: Boolean = false,
    val isFullScreen: Boolean = false,
    val isOfflineCopy: Boolean = false,
    val isRemoteServerFile: Boolean = false,
    val bookmarks: List<BookmarkItem> = emptyList(),
    val isSearchBarVisible: Boolean = false,
    val searchQuery: String = "",
    val matchingPages: List<Int> = emptyList(),
    val activeMatchIndex: Int = 0,
) {
    val isCurrentPageBookmarked: Boolean
        get() = bookmarks.any { it.pageNumber == currentPage }
}

class PdfReaderViewModel(
    private val bookId: String,
    private val textbookRepo: TextbookRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PdfReaderUiState())
    val uiState: StateFlow<PdfReaderUiState> = _uiState.asStateFlow()

    private val rendererMutex = Mutex()
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var pdfRenderer: PdfRenderer? = null
    private var searchablePages: List<String> = emptyList()
    private var lastRenderWidthPx: Int = 1080

    init {
        loadDocument()
        observeBookmarks()
    }

    private fun observeBookmarks() {
        viewModelScope.launch {
            textbookRepo.observeBookmarksForBook(bookId).collect { list ->
                _uiState.update { it.copy(bookmarks = list) }
            }
        }
    }

    fun loadDocument() {
        viewModelScope.launch {
            val book = textbookRepo.getBookById(bookId)
            if (book == null) {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Book not found") }
                return@launch
            }
            _uiState.update { it.copy(book = book, isLoading = true, errorMessage = null) }
            try {
                val resolved = textbookRepo.resolvePdfForReading(book)
                searchablePages = resolved.searchablePageTexts

                val savedProgress = textbookRepo.getReadingProgress(bookId)
                val pageCount = withContext(Dispatchers.IO) {
                    rendererMutex.withLock {
                        closeRendererLocked()
                        val pfd = ParcelFileDescriptor.open(resolved.file, ParcelFileDescriptor.MODE_READ_ONLY)
                        val renderer = PdfRenderer(pfd)
                        fileDescriptor = pfd
                        pdfRenderer = renderer
                        renderer.pageCount
                    }
                }

                val startPage = (savedProgress?.lastReadPage ?: 0).coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        totalPages = pageCount,
                        currentPage = startPage,
                        isOfflineCopy = resolved.isOfflineCopy,
                        isRemoteServerFile = resolved.isRemoteServerFile,
                    )
                }
                renderPage(startPage, lastRenderWidthPx)
                textbookRepo.saveReadingProgress(bookId, startPage, pageCount)
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = t.localizedMessage ?: "Failed to open PDF")
                }
            }
        }
    }

    fun onViewportWidthChanged(widthPx: Int) {
        if (widthPx > 100 && kotlin.math.abs(widthPx - lastRenderWidthPx) > 80) {
            lastRenderWidthPx = widthPx
            if (_uiState.value.totalPages > 0) {
                renderPage(_uiState.value.currentPage, widthPx)
            }
        }
    }

    fun goToPage(pageIndex: Int) {
        val total = _uiState.value.totalPages
        if (total <= 0) return
        val clamped = pageIndex.coerceIn(0, total - 1)
        if (clamped == _uiState.value.currentPage && _uiState.value.renderedBitmap != null) return
        _uiState.update { it.copy(currentPage = clamped) }
        renderPage(clamped, lastRenderWidthPx)
        viewModelScope.launch {
            textbookRepo.saveReadingProgress(bookId, clamped, total)
        }
    }

    fun nextPage() = goToPage(_uiState.value.currentPage + 1)

    fun previousPage() = goToPage(_uiState.value.currentPage - 1)

    fun zoomIn() {
        _uiState.update { it.copy(zoomScale = (it.zoomScale + 0.35f).coerceAtMost(3.0f)) }
    }

    fun zoomOut() {
        _uiState.update { it.copy(zoomScale = (it.zoomScale - 0.35f).coerceAtLeast(1.0f)) }
    }

    fun updateZoom(scale: Float) {
        _uiState.update { it.copy(zoomScale = scale.coerceIn(1.0f, 3.0f)) }
    }

    fun resetZoom() {
        _uiState.update { it.copy(zoomScale = 1.0f) }
    }

    fun toggleNightMode() {
        _uiState.update { it.copy(isNightMode = !it.isNightMode) }
    }

    fun toggleFullScreen() {
        _uiState.update { it.copy(isFullScreen = !it.isFullScreen) }
    }

    fun toggleBookmarkCurrentPage() {
        val state = _uiState.value
        val page = state.currentPage
        viewModelScope.launch {
            textbookRepo.toggleBookmark(
                bookId = bookId,
                pageNumber = page,
                note = state.book?.titleBn ?: "",
            )
        }
    }

    fun toggleSearchBar() {
        _uiState.update {
            it.copy(
                isSearchBarVisible = !it.isSearchBarVisible,
                searchQuery = if (it.isSearchBarVisible) "" else it.searchQuery,
                matchingPages = if (it.isSearchBarVisible) emptyList() else it.matchingPages,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        val trimmed = query.trim().lowercase()
        val matches = if (trimmed.isEmpty()) {
            emptyList()
        } else {
            searchablePages.mapIndexedNotNull { idx, text ->
                if (text.lowercase().contains(trimmed) && idx < _uiState.value.totalPages) idx else null
            }
        }
        _uiState.update {
            it.copy(
                searchQuery = query,
                matchingPages = matches,
                activeMatchIndex = 0,
            )
        }
        if (matches.isNotEmpty()) {
            goToPage(matches.first())
        }
    }

    fun nextSearchMatch() {
        val matches = _uiState.value.matchingPages
        if (matches.isEmpty()) return
        val nextIdx = (_uiState.value.activeMatchIndex + 1) % matches.size
        _uiState.update { it.copy(activeMatchIndex = nextIdx) }
        goToPage(matches[nextIdx])
    }

    private fun renderPage(pageIndex: Int, targetWidthPx: Int) {
        viewModelScope.launch {
            val bitmap = withContext(Dispatchers.IO) {
                rendererMutex.withLock {
                    val renderer = pdfRenderer ?: return@withLock null
                    if (pageIndex < 0 || pageIndex >= renderer.pageCount) return@withLock null
                    renderer.openPage(pageIndex).use { page ->
                        val width = targetWidthPx.coerceIn(720, 1800)
                        val height = ((width.toFloat() / page.width.toFloat()) * page.height.toFloat()).toInt().coerceAtLeast(1)
                        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    }
                }
            }
            if (bitmap != null) {
                _uiState.update { it.copy(renderedBitmap = bitmap) }
            }
        }
    }

    private fun closeRendererLocked() {
        runCatching { pdfRenderer?.close() }
        runCatching { fileDescriptor?.close() }
        pdfRenderer = null
        fileDescriptor = null
    }

    override fun onCleared() {
        super.onCleared()
        runCatching { pdfRenderer?.close() }
        runCatching { fileDescriptor?.close() }
        pdfRenderer = null
        fileDescriptor = null
    }

    companion object {
        fun factory(
            bookId: String,
            textbookRepo: TextbookRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                PdfReaderViewModel(bookId, textbookRepo) as T
        }
    }
}
