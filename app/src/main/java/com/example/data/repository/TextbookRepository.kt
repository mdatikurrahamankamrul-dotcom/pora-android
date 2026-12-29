package com.example.data.repository

import android.content.Context
import com.example.data.catalog.BangladeshCurriculumCatalog
import com.example.data.local.BookmarkEntity
import com.example.data.local.LocalSamplePdfGenerator
import com.example.data.local.NotificationEntity
import com.example.data.local.PoraDao
import com.example.data.local.PoraPreferencesDataStore
import com.example.data.local.ReadingProgressEntity
import com.example.data.remote.BackendNetworkFactory
import com.example.domain.model.AppLanguage
import com.example.domain.model.BookmarkItem
import com.example.domain.model.EducationCategory
import com.example.domain.model.NotificationItem
import com.example.domain.model.NotificationPreferences
import com.example.domain.model.NotificationType
import com.example.domain.model.ReadingProgress
import com.example.domain.model.Textbook
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserProfileState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ResolvedPdfSource(
    val file: File,
    val isOfflineCopy: Boolean,
    val isRemoteServerFile: Boolean,
    val searchablePageTexts: List<String>,
)

class TextbookRepository(
    private val context: Context,
    private val dao: PoraDao,
    private val preferences: PoraPreferencesDataStore,
    private val downloadRepo: DownloadManagerRepository,
) {
    val allTextbooks: List<Textbook> = BangladeshCurriculumCatalog.allBooks

    val userProfileFlow: Flow<UserProfileState> = preferences.userProfileFlow

    val readingProgressMapFlow: Flow<Map<String, ReadingProgress>> =
        dao.observeAllReadingProgress().map { items ->
            items.associate {
                it.bookId to ReadingProgress(
                    bookId = it.bookId,
                    lastReadPage = it.lastReadPage,
                    totalPages = it.totalPages,
                    lastOpenedMillis = it.lastOpenedMillis,
                )
            }
        }

    val recentReadingHistoryFlow: Flow<List<ReadingProgress>> =
        dao.observeAllReadingProgress().map { items ->
            items.map {
                ReadingProgress(
                    bookId = it.bookId,
                    lastReadPage = it.lastReadPage,
                    totalPages = it.totalPages,
                    lastOpenedMillis = it.lastOpenedMillis,
                )
            }
        }

    val allBookmarksFlow: Flow<List<BookmarkItem>> =
        dao.observeAllBookmarks().map { entities ->
            entities.map {
                BookmarkItem(
                    id = it.id,
                    bookId = it.bookId,
                    pageNumber = it.pageNumber,
                    note = it.note,
                    createdAtMillis = it.createdAtMillis,
                )
            }
        }

    fun observeBookmarksForBook(bookId: String): Flow<List<BookmarkItem>> =
        dao.observeBookmarksForBook(bookId).map { entities ->
            entities.map {
                BookmarkItem(
                    id = it.id,
                    bookId = it.bookId,
                    pageNumber = it.pageNumber,
                    note = it.note,
                    createdAtMillis = it.createdAtMillis,
                )
            }
        }

    val notificationsFlow: Flow<List<NotificationItem>> =
        dao.observeNotifications().map { entities ->
            entities.map {
                NotificationItem(
                    id = it.id,
                    type = runCatching { NotificationType.valueOf(it.type) }
                        .getOrDefault(NotificationType.ANNOUNCEMENT),
                    titleBn = it.titleBn,
                    titleEn = it.titleEn,
                    bodyBn = it.bodyBn,
                    bodyEn = it.bodyEn,
                    timestampLabelBn = it.timestampLabelBn,
                    timestampLabelEn = it.timestampLabelEn,
                    isUnread = it.isUnread,
                )
            }
        }

    val unreadNotificationCountFlow: Flow<Int> = dao.observeUnreadNotificationCount()

    fun getBookById(bookId: String): Textbook? = allTextbooks.firstOrNull { it.id == bookId }

    fun getBooksByCategory(category: EducationCategory): List<Textbook> =
        allTextbooks.filter { it.category == category }

    fun getClassBookCount(category: EducationCategory, classLevel: Int): Int =
        allTextbooks.count { it.category == category && it.classLevel == classLevel }

    /**
     * Resolves a textbook PDF for either Offline Reading (from private internal storage)
     * or Online Reading (from configured remote Backend -> CDN into temporary cacheDir,
     * never permanently stored in filesDir).
     */
    suspend fun resolvePdfForReading(book: Textbook): ResolvedPdfSource = withContext(Dispatchers.IO) {
        val searchIndex = LocalSamplePdfGenerator.buildSearchablePageTexts(book)
        val offlineFile = downloadRepo.getOfflinePdfFileIfExists(book.id)
        if (offlineFile != null) {
            return@withContext ResolvedPdfSource(
                file = offlineFile,
                isOfflineCopy = true,
                isRemoteServerFile = false,
                searchablePageTexts = searchIndex,
            )
        }

        // Online Reading mode: use temporary cache directory only (never permanent local storage)
        val tempDir = File(context.cacheDir, "online_pdfs").apply { mkdirs() }
        // Evict stale temporary online files if cache grows beyond 4 files
        tempDir.listFiles()?.sortedBy { it.lastModified() }?.let { files ->
            if (files.size > 4) {
                files.take(files.size - 4).forEach { it.delete() }
            }
        }
        val tempFile = File(tempDir, "${book.id}_stream.pdf")

        val profile = preferences.userProfileFlow.first()
        val apiService = BackendNetworkFactory.createApiService(profile.backendBaseUrl)
        var fetchedRemote = false

        if (apiService != null) {
            try {
                val signedRes = apiService.getTemporaryPdfUrl(book.id, mode = "stream")
                val signedUrl = signedRes.body()?.signedCdnUrl
                if (signedRes.isSuccessful && !signedUrl.isNullOrBlank() && BackendNetworkFactory.isValidHttpsUrl(signedUrl)) {
                    val pdfResponse = apiService.downloadPdfFromSignedCdn(signedUrl)
                    val body = pdfResponse.body()
                    if (pdfResponse.isSuccessful && body != null) {
                        body.byteStream().use { input ->
                            FileOutputStream(tempFile).use { output ->
                                input.copyTo(output)
                            }
                        }
                        fetchedRemote = true
                    }
                }
            } catch (_: Exception) {
                // Fall back gracefully to 2027 curriculum preview PDF if remote server is unreachable
            }
        }

        if (!fetchedRemote && (!tempFile.exists() || tempFile.length() == 0L)) {
            LocalSamplePdfGenerator.generatePdfFile(context, book, tempFile)
        }

        ResolvedPdfSource(
            file = tempFile,
            isOfflineCopy = false,
            isRemoteServerFile = fetchedRemote,
            searchablePageTexts = searchIndex,
        )
    }

    suspend fun clearOnlineTempCache(): Long = withContext(Dispatchers.IO) {
        val tempDir = File(context.cacheDir, "online_pdfs")
        var freed = 0L
        tempDir.listFiles()?.forEach { file ->
            freed += file.length()
            file.delete()
        }
        freed
    }

    suspend fun saveReadingProgress(bookId: String, page: Int, totalPages: Int) {
        dao.upsertReadingProgress(
            ReadingProgressEntity(
                bookId = bookId,
                lastReadPage = page,
                totalPages = totalPages,
                lastOpenedMillis = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun getReadingProgress(bookId: String): ReadingProgress? =
        dao.getReadingProgress(bookId)?.let {
            ReadingProgress(
                bookId = it.bookId,
                lastReadPage = it.lastReadPage,
                totalPages = it.totalPages,
                lastOpenedMillis = it.lastOpenedMillis,
            )
        }

    suspend fun toggleBookmark(bookId: String, pageNumber: Int, note: String): Boolean {
        val existing = dao.observeBookmarksForBook(bookId).first()
            .firstOrNull { it.pageNumber == pageNumber }
        return if (existing != null) {
            dao.deleteBookmark(bookId, pageNumber)
            false
        } else {
            dao.insertBookmark(
                BookmarkEntity(
                    bookId = bookId,
                    pageNumber = pageNumber,
                    note = note,
                    createdAtMillis = System.currentTimeMillis(),
                ),
            )
            true
        }
    }

    suspend fun setLanguage(language: AppLanguage) = preferences.setLanguage(language)
    suspend fun setPreferredCategory(category: EducationCategory) = preferences.setPreferredCategory(category)
    suspend fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)
    suspend fun updateProfile(name: String, email: String, isGuest: Boolean) =
        preferences.updateProfile(name, email, isGuest)
    suspend fun updateNotificationPrefs(update: (NotificationPreferences) -> NotificationPreferences) =
        preferences.updateNotificationPrefs(update)
    suspend fun setBackendBaseUrl(url: String) = preferences.setBackendBaseUrl(url)
    suspend fun markAllNotificationsRead() = dao.markAllNotificationsRead()

    suspend fun seedInitialNotificationsIfNeeded() {
        val current = dao.observeNotifications().first()
        if (current.isNotEmpty()) return
        val now = System.currentTimeMillis()
        dao.insertNotifications(
            listOf(
                NotificationEntity(
                    id = "notif_2027_launch",
                    type = NotificationType.NEW_ACADEMIC_YEAR.name,
                    titleBn = "২০২৭ শিক্ষাবর্ষের পাঠ্যবই যুক্ত হয়েছে",
                    titleEn = "2027 Academic Year Catalog Ready",
                    bodyBn = "সাধারণ শিক্ষা (১ম–১০ম শ্রেণি) ও মাদ্রাসা শিক্ষা (ইবতেদায়ি ও দাখিল ১ম–১০ম শ্রেণি) আলাদাভাবে সাজানো হয়েছে।",
                    bodyEn = "General Education (Classes 1–10) and Madrasa Education (Ebtedayee & Dakhil 1–10) are organized separately.",
                    timestampLabelBn = "আজ",
                    timestampLabelEn = "Today",
                    isUnread = true,
                    createdAtMillis = now,
                ),
                NotificationEntity(
                    id = "notif_offline_feature",
                    type = NotificationType.ANNOUNCEMENT.name,
                    titleBn = "অনলাইন পড়া ও অফলাইন ডাউনলোড সুবিধা",
                    titleEn = "Online Stream & Offline Download",
                    bodyBn = "যেকোনো বই অস্থায়ী ক্যাশে অনলাইনে পড়ুন অথবা প্রাইভেট অফলাইন স্টোরেজে ডাউনলোড করে ইন্টারনেট ছাড়াই পড়ুন।",
                    bodyEn = "Read textbooks via temporary online stream or download complete PDFs to private offline storage.",
                    timestampLabelBn = "সাম্প্রতিক",
                    timestampLabelEn = "Recent",
                    isUnread = true,
                    createdAtMillis = now - 3_600_000L,
                ),
                NotificationEntity(
                    id = "notif_updated_books",
                    type = NotificationType.UPDATED_TEXTBOOK.name,
                    titleBn = "২০২৭ সালের বিজ্ঞান ও গণিত সংস্করণ",
                    titleEn = "2027 Science & Mathematics Editions",
                    bodyBn = "নবম-দশম শ্রেণির পদার্থবিজ্ঞান, রসায়ন, জীববিজ্ঞান ও দাখিল হাদিস শরিফ তালিকা যুক্ত করা হয়েছে।",
                    bodyEn = "Class 9–10 Physics, Chemistry, Biology, and Dakhil Hadith Sharif listings have been added.",
                    timestampLabelBn = "গতকাল",
                    timestampLabelEn = "Yesterday",
                    isUnread = false,
                    createdAtMillis = now - 86_400_000L,
                ),
            ),
        )
    }
}
