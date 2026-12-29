package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloaded_books")
data class DownloadedBookEntity(
    @PrimaryKey val bookId: String,
    val status: String, // QUEUED, DOWNLOADING, DOWNLOADED, FAILED
    val progressPercent: Int,
    val localFilePath: String?,
    val fileSizeBytes: Long,
    val downloadedAtMillis: Long,
    val errorMessage: String? = null,
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val bookId: String,
    val lastReadPage: Int,
    val totalPages: Int,
    val lastOpenedMillis: Long,
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val bookId: String,
    val pageNumber: Int,
    val note: String,
    val createdAtMillis: Long,
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val type: String,
    val titleBn: String,
    val titleEn: String,
    val bodyBn: String,
    val bodyEn: String,
    val timestampLabelBn: String,
    val timestampLabelEn: String,
    val isUnread: Boolean,
    val createdAtMillis: Long,
)
