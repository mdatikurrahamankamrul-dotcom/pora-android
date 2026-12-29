package com.example.feature.downloads

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.DownloadManagerRepository
import com.example.data.repository.TextbookRepository
import com.example.domain.model.DownloadState
import com.example.domain.model.DownloadStatus
import com.example.domain.model.ReadingProgress
import com.example.domain.model.Textbook
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DownloadsUiState(
    val downloadedBooks: List<Triple<Textbook, DownloadState, ReadingProgress?>> = emptyList(),
    val activeOrFailedBooks: List<Pair<Textbook, DownloadState>> = emptyList(),
    val totalUsedBytes: Long = 0L,
    val storageQuotaBytes: Long = 200L * 1024L * 1024L,
)

class DownloadsViewModel(
    private val textbookRepo: TextbookRepository,
    private val downloadRepo: DownloadManagerRepository,
) : ViewModel() {

    val uiState: StateFlow<DownloadsUiState> = combine(
        downloadRepo.downloadsMapFlow,
        textbookRepo.readingProgressMapFlow,
    ) { downloadsMap, progressMap ->
        val booksById = textbookRepo.allTextbooks.associateBy { it.id }

        val downloaded = downloadsMap.values
            .filter { it.status == DownloadStatus.DOWNLOADED }
            .sortedByDescending { it.downloadedAtMillis }
            .mapNotNull { dl ->
                booksById[dl.bookId]?.let { Triple(it, dl, progressMap[dl.bookId]) }
            }

        val queue = downloadsMap.values
            .filter {
                it.status == DownloadStatus.DOWNLOADING ||
                    it.status == DownloadStatus.QUEUED ||
                    it.status == DownloadStatus.FAILED
            }
            .mapNotNull { dl ->
                booksById[dl.bookId]?.let { it to dl }
            }

        val usedBytes = downloaded.sumOf { it.second.fileSizeBytes }

        DownloadsUiState(
            downloadedBooks = downloaded,
            activeOrFailedBooks = queue,
            totalUsedBytes = usedBytes,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DownloadsUiState(),
    )

    fun cancelDownload(bookId: String) {
        viewModelScope.launch { downloadRepo.cancelDownload(bookId) }
    }

    fun retryDownload(bookId: String) {
        viewModelScope.launch { downloadRepo.retryDownload(bookId) }
    }

    fun deleteDownloadedBook(bookId: String) {
        viewModelScope.launch { downloadRepo.deleteDownloadedBook(bookId) }
    }

    companion object {
        fun factory(
            textbookRepo: TextbookRepository,
            downloadRepo: DownloadManagerRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                DownloadsViewModel(textbookRepo, downloadRepo) as T
        }
    }
}
