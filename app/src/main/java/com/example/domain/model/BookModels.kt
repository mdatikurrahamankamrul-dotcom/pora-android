package com.example.domain.model

enum class EducationCategory(val id: String) {
    GENERAL("general"),
    MADRASA("madrasa");

    companion object {
        fun fromId(id: String?): EducationCategory =
            entries.firstOrNull { it.id == id } ?: GENERAL
    }
}

enum class BookLanguage(val id: String) {
    BENGALI("bn"),
    ENGLISH("en"),
    ARABIC("ar");

    companion object {
        fun fromId(id: String?): BookLanguage =
            entries.firstOrNull { it.id == id } ?: BENGALI
    }
}

enum class AppLanguage(val code: String) {
    BENGALI("bn"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: BENGALI
    }
}

enum class ThemeMode(val id: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromId(id: String?): ThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

enum class DownloadStatus {
    NOT_DOWNLOADED,
    QUEUED,
    DOWNLOADING,
    DOWNLOADED,
    FAILED,
}

data class Textbook(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val titleAr: String? = null,
    val subjectBn: String,
    val subjectEn: String,
    val category: EducationCategory,
    val classLevel: Int, // 1..10
    val academicYear: Int = 2027,
    val language: BookLanguage,
    val fileSizeMb: Double,
    val pageCount: Int,
    val coverPrimaryHex: Long,
    val coverSecondaryHex: Long,
    val isPopular: Boolean = false,
    val isRecentlyAdded: Boolean = false,
    val editionLabelBn: String = "২০২৭ সংস্করণ",
    val editionLabelEn: String = "2027 Edition",
    val boardNameBn: String,
    val boardNameEn: String,
    val remotePdfEndpointPath: String, // Relative endpoint on backend API, never fabricated external URL
    val sampleChaptersBn: List<String>,
    val sampleChaptersEn: List<String>,
) {
    fun displayTitle(appLanguage: AppLanguage): String =
        if (appLanguage == AppLanguage.BENGALI) titleBn else titleEn

    fun displaySubject(appLanguage: AppLanguage): String =
        if (appLanguage == AppLanguage.BENGALI) subjectBn else subjectEn

    fun displayEdition(appLanguage: AppLanguage): String =
        if (appLanguage == AppLanguage.BENGALI) editionLabelBn else editionLabelEn

    fun displayBoard(appLanguage: AppLanguage): String =
        if (appLanguage == AppLanguage.BENGALI) boardNameBn else boardNameEn
}

data class DownloadState(
    val bookId: String,
    val status: DownloadStatus,
    val progressPercent: Int = 0,
    val localFilePath: String? = null,
    val fileSizeBytes: Long = 0L,
    val downloadedAtMillis: Long = 0L,
    val errorMessage: String? = null,
)

data class ReadingProgress(
    val bookId: String,
    val lastReadPage: Int,
    val totalPages: Int,
    val lastOpenedMillis: Long,
) {
    val progressFraction: Float
        get() = if (totalPages <= 0) 0f else ((lastReadPage + 1).toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)
}

data class BookmarkItem(
    val id: Long = 0L,
    val bookId: String,
    val pageNumber: Int, // 0-indexed internally, displayed 1-indexed
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

data class NotificationItem(
    val id: String,
    val type: NotificationType,
    val titleBn: String,
    val titleEn: String,
    val bodyBn: String,
    val bodyEn: String,
    val timestampLabelBn: String,
    val timestampLabelEn: String,
    val isUnread: Boolean = true,
)

enum class NotificationType {
    NEW_TEXTBOOK,
    UPDATED_TEXTBOOK,
    NEW_ACADEMIC_YEAR,
    ANNOUNCEMENT,
    DOWNLOAD_COMPLETE,
}

data class NotificationPreferences(
    val newTextbooks: Boolean = true,
    val updatedTextbooks: Boolean = true,
    val newAcademicYear: Boolean = true,
    val announcements: Boolean = true,
    val downloadCompletion: Boolean = true,
)

data class UserProfileState(
    val isGuest: Boolean = true,
    val displayName: String = "শিক্ষার্থী (অতিথি)",
    val email: String = "guest@pora.edu.bd",
    val preferredLanguage: AppLanguage = AppLanguage.BENGALI,
    val preferredCategory: EducationCategory = EducationCategory.GENERAL,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notificationPreferences: NotificationPreferences = NotificationPreferences(),
    val backendBaseUrl: String = "", // Empty until an authorized admin/server URL is configured
)

/**
 * Contract describing admin content management capabilities.
 * Ordinary student clients keep admin mutation disabled and gated behind role-based auth.
 */
data class AdminPortalContract(
    val requiresAdminJwt: Boolean = true,
    val capabilities: List<String> = listOf(
        "Add New Books",
        "Upload Official PDF",
        "Edit Book Details",
        "Delete Books",
        "Change Book Covers",
        "Manage Classes & Subjects",
        "Manage General & Madrasa Categories",
        "Manage Academic Years",
        "Publish / Unpublish Textbooks",
    ),
)
