package com.example.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.DownloadManagerRepository
import com.example.data.repository.TextbookRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.DownloadState
import com.example.domain.model.DownloadStatus
import com.example.domain.model.NotificationItem
import com.example.domain.model.ReadingProgress
import com.example.domain.model.Textbook
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HomeUiState(
    val popularBooks: List<Textbook> = emptyList(),
    val recentlyAddedBooks: List<Textbook> = emptyList(),
    val recentlyReadBooks: List<Pair<Textbook, ReadingProgress>> = emptyList(),
    val continueReading: Pair<Textbook, ReadingProgress>? = null,
    val downloadedBooks: List<Pair<Textbook, DownloadState>> = emptyList(),
    val downloadsMap: Map<String, DownloadState> = emptyMap(),
    val notifications: List<NotificationItem> = emptyList(),
    val unreadNotificationCount: Int = 0,
)

class HomeViewModel(
    private val textbookRepo: TextbookRepository,
    private val downloadRepo: DownloadManagerRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        textbookRepo.recentReadingHistoryFlow,
        downloadRepo.downloadsMapFlow,
        textbookRepo.notificationsFlow,
        textbookRepo.unreadNotificationCountFlow,
    ) { history, downloads, notifications, unreadCount ->
        val allBooks = textbookRepo.allTextbooks
        val bookById = allBooks.associateBy { it.id }

        val historyPairs = history.mapNotNull { prog ->
            bookById[prog.bookId]?.let { it to prog }
        }
        val downloadedPairs = downloads.values
            .filter { it.status == DownloadStatus.DOWNLOADED }
            .sortedByDescending { it.downloadedAtMillis }
            .mapNotNull { dl -> bookById[dl.bookId]?.let { it to dl } }

        HomeUiState(
            popularBooks = allBooks.filter { it.isPopular },
            recentlyAddedBooks = allBooks.filter { it.isRecentlyAdded },
            recentlyReadBooks = historyPairs.take(8),
            continueReading = historyPairs.firstOrNull(),
            downloadedBooks = downloadedPairs,
            downloadsMap = downloads,
            notifications = notifications,
            unreadNotificationCount = unreadCount,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState(
            popularBooks = textbookRepo.allTextbooks.filter { it.isPopular },
            recentlyAddedBooks = textbookRepo.allTextbooks.filter { it.isRecentlyAdded },
        ),
    )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { textbookRepo.setLanguage(language) }
    }

    fun startDownload(bookId: String) {
        viewModelScope.launch { downloadRepo.enqueueDownload(bookId) }
    }

    fun cancelDownload(bookId: String) {
        viewModelScope.launch { downloadRepo.cancelDownload(bookId) }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch { textbookRepo.markAllNotificationsRead() }
    }

    companion object {
        fun factory(
            textbookRepo: TextbookRepository,
            downloadRepo: DownloadManagerRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                HomeViewModel(textbookRepo, downloadRepo) as T
        }
    }
}
