package com.example.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.DownloadManagerRepository
import com.example.data.repository.TextbookRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.BookmarkItem
import com.example.domain.model.DownloadStatus
import com.example.domain.model.EducationCategory
import com.example.domain.model.NotificationPreferences
import com.example.domain.model.ReadingProgress
import com.example.domain.model.Textbook
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserProfileState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    val profile: UserProfileState = UserProfileState(),
    val readingHistory: List<Pair<Textbook, ReadingProgress>> = emptyList(),
    val bookmarks: List<Pair<Textbook, BookmarkItem>> = emptyList(),
    val downloadedCount: Int = 0,
    val cacheClearedMessage: String? = null,
)

class ProfileViewModel(
    private val textbookRepo: TextbookRepository,
    private val downloadRepo: DownloadManagerRepository,
) : ViewModel() {

    private val messageFlow = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ProfileUiState> = combine(
        textbookRepo.userProfileFlow,
        textbookRepo.recentReadingHistoryFlow,
        textbookRepo.allBookmarksFlow,
        downloadRepo.downloadsMapFlow,
        messageFlow,
    ) { profile, history, bookmarks, downloads, msg ->
        val bookById = textbookRepo.allTextbooks.associateBy { it.id }
        ProfileUiState(
            profile = profile,
            readingHistory = history.mapNotNull { prog -> bookById[prog.bookId]?.let { it to prog } },
            bookmarks = bookmarks.mapNotNull { bm -> bookById[bm.bookId]?.let { it to bm } },
            downloadedCount = downloads.values.count { it.status == DownloadStatus.DOWNLOADED },
            cacheClearedMessage = msg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProfileUiState(),
    )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { textbookRepo.setLanguage(language) }
    }

    fun setPreferredCategory(category: EducationCategory) {
        viewModelScope.launch { textbookRepo.setPreferredCategory(category) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { textbookRepo.setThemeMode(mode) }
    }

    fun updateProfile(name: String, email: String) {
        viewModelScope.launch {
            val isGuest = email.equals("guest@pora.edu.bd", ignoreCase = true) || name.isBlank()
            textbookRepo.updateProfile(
                name = name.ifBlank { "Student" },
                email = email.ifBlank { "guest@pora.edu.bd" },
                isGuest = isGuest,
            )
        }
    }

    fun updateNotificationPrefs(update: (NotificationPreferences) -> NotificationPreferences) {
        viewModelScope.launch { textbookRepo.updateNotificationPrefs(update) }
    }

    fun setBackendBaseUrl(url: String) {
        viewModelScope.launch { textbookRepo.setBackendBaseUrl(url) }
    }

    fun clearOnlineCache(successMessage: String) {
        viewModelScope.launch {
            textbookRepo.clearOnlineTempCache()
            messageFlow.value = successMessage
        }
    }

    fun dismissMessage() {
        messageFlow.value = null
    }

    companion object {
        fun factory(
            textbookRepo: TextbookRepository,
            downloadRepo: DownloadManagerRepository,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                ProfileViewModel(textbookRepo, downloadRepo) as T
        }
    }
}
