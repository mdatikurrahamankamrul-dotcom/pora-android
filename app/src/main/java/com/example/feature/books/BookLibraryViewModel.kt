package com.example.feature.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.repository.DownloadManagerRepository
import com.example.data.repository.TextbookRepository
import com.example.domain.model.BookLanguage
import com.example.domain.model.DownloadState
import com.example.domain.model.EducationCategory
import com.example.domain.model.ReadingProgress
import com.example.domain.model.Textbook
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BookFilterState(
    val query: String = "",
    val selectedCategory: EducationCategory? = null,
    val selectedClass: Int? = null,
    val selectedLanguage: BookLanguage? = null,
    val selectedSubjectEn: String? = null,
    val academicYear: Int = 2027,
)

data class BookLibraryUiState(
    val filter: BookFilterState = BookFilterState(),
    val books: List<Textbook> = emptyList(),
    val availableSubjects: List<Pair<String, String>> = emptyList(), // (subjectEn, subjectBn)
    val downloadsMap: Map<String, DownloadState> = emptyMap(),
    val progressMap: Map<String, ReadingProgress> = emptyMap(),
)

class BookLibraryViewModel(
    private val textbookRepo: TextbookRepository,
    private val downloadRepo: DownloadManagerRepository,
    initialCategory: EducationCategory? = null,
    initialClass: Int? = null,
) : ViewModel() {

    private val filterFlow = MutableStateFlow(
        BookFilterState(
            selectedCategory = initialCategory,
            selectedClass = initialClass,
        ),
    )

    val uiState: StateFlow<BookLibraryUiState> = combine(
        filterFlow,
        downloadRepo.downloadsMapFlow,
        textbookRepo.readingProgressMapFlow,
    ) { filter, downloads, progress ->
        val all = textbookRepo.allTextbooks
        val categoryFiltered = if (filter.selectedCategory != null) {
            all.filter { it.category == filter.selectedCategory }
        } else {
            all
        }
        val subjects = categoryFiltered
            .distinctBy { it.subjectEn }
            .map { it.subjectEn to it.subjectBn }

        val q = filter.query.trim().lowercase()
        val filtered = categoryFiltered.filter { book ->
            val matchesClass = filter.selectedClass == null || book.classLevel == filter.selectedClass
            val matchesLang = filter.selectedLanguage == null || book.language == filter.selectedLanguage
            val matchesSubj = filter.selectedSubjectEn == null || book.subjectEn == filter.selectedSubjectEn
            val matchesYear = book.academicYear == filter.academicYear
            val matchesQuery = q.isEmpty() ||
                book.titleBn.lowercase().contains(q) ||
                book.titleEn.lowercase().contains(q) ||
                book.subjectBn.lowercase().contains(q) ||
                book.subjectEn.lowercase().contains(q) ||
                (book.titleAr?.lowercase()?.contains(q) == true) ||
                "class ${book.classLevel}".contains(q)
            matchesClass && matchesLang && matchesSubj && matchesYear && matchesQuery
        }

        BookLibraryUiState(
            filter = filter,
            books = filtered,
            availableSubjects = subjects,
            downloadsMap = downloads,
            progressMap = progress,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BookLibraryUiState(filter = filterFlow.value),
    )

    fun setInitialScope(category: EducationCategory?, classLevel: Int?) {
        filterFlow.update {
            it.copy(
                selectedCategory = category,
                selectedClass = classLevel,
                selectedSubjectEn = null,
            )
        }
    }

    fun updateQuery(query: String) {
        filterFlow.update { it.copy(query = query) }
    }

    fun selectCategory(category: EducationCategory?) {
        filterFlow.update { it.copy(selectedCategory = category, selectedSubjectEn = null) }
    }

    fun selectClass(classLevel: Int?) {
        filterFlow.update { it.copy(selectedClass = classLevel) }
    }

    fun selectLanguage(language: BookLanguage?) {
        filterFlow.update { it.copy(selectedLanguage = language) }
    }

    fun selectSubject(subjectEn: String?) {
        filterFlow.update { it.copy(selectedSubjectEn = subjectEn) }
    }

    fun clearFilters() {
        filterFlow.value = BookFilterState()
    }

    fun startDownload(bookId: String) {
        viewModelScope.launch { downloadRepo.enqueueDownload(bookId) }
    }

    fun cancelDownload(bookId: String) {
        viewModelScope.launch { downloadRepo.cancelDownload(bookId) }
    }

    fun retryDownload(bookId: String) {
        viewModelScope.launch { downloadRepo.retryDownload(bookId) }
    }

    fun deleteDownload(bookId: String) {
        viewModelScope.launch { downloadRepo.deleteDownloadedBook(bookId) }
    }

    companion object {
        fun factory(
            textbookRepo: TextbookRepository,
            downloadRepo: DownloadManagerRepository,
            initialCategory: EducationCategory? = null,
            initialClass: Int? = null,
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                BookLibraryViewModel(textbookRepo, downloadRepo, initialCategory, initialClass) as T
        }
    }
}
