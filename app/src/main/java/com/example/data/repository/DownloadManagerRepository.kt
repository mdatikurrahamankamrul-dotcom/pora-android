package com.example.data.repository

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.data.local.DownloadedBookEntity
import com.example.data.local.PoraDao
import com.example.domain.model.DownloadState
import com.example.domain.model.DownloadStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class DownloadManagerRepository(
    private val context: Context,
    private val dao: PoraDao,
) {
    private val workManager: WorkManager by lazy { WorkManager.getInstance(context) }

    val downloadsMapFlow: Flow<Map<String, DownloadState>> =
        dao.observeAllDownloads().map { entities ->
            entities.associate { entity ->
                val status = runCatching { DownloadStatus.valueOf(entity.status) }
                    .getOrDefault(DownloadStatus.NOT_DOWNLOADED)
                val validFile = entity.localFilePath?.let { File(it).exists() } == true
                val resolvedStatus = if (status == DownloadStatus.DOWNLOADED && !validFile) {
                    DownloadStatus.NOT_DOWNLOADED
                } else {
                    status
                }
                entity.bookId to DownloadState(
                    bookId = entity.bookId,
                    status = resolvedStatus,
                    progressPercent = entity.progressPercent,
                    localFilePath = if (validFile) entity.localFilePath else null,
                    fileSizeBytes = entity.fileSizeBytes,
                    downloadedAtMillis = entity.downloadedAtMillis,
                    errorMessage = entity.errorMessage,
                )
            }
        }

    suspend fun enqueueDownload(bookId: String) {
        dao.upsertDownload(
            DownloadedBookEntity(
                bookId = bookId,
                status = DownloadStatus.QUEUED.name,
                progressPercent = 0,
                localFilePath = null,
                fileSizeBytes = 0L,
                downloadedAtMillis = System.currentTimeMillis(),
            ),
        )
        val request = OneTimeWorkRequestBuilder<DownloadWorker>()
            .setInputData(workDataOf(DownloadWorker.KEY_BOOK_ID to bookId))
            .build()
        workManager.enqueueUniqueWork(
            DownloadWorker.workName(bookId),
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    suspend fun cancelDownload(bookId: String) {
        workManager.cancelUniqueWork(DownloadWorker.workName(bookId))
        withContext(Dispatchers.IO) {
            File(context.filesDir, "textbooks/$bookId.pdf.part").delete()
        }
        dao.deleteDownload(bookId)
    }

    suspend fun retryDownload(bookId: String) {
        enqueueDownload(bookId)
    }

    suspend fun deleteDownloadedBook(bookId: String) {
        workManager.cancelUniqueWork(DownloadWorker.workName(bookId))
        withContext(Dispatchers.IO) {
            File(context.filesDir, "textbooks/$bookId.pdf").delete()
            File(context.filesDir, "textbooks/$bookId.pdf.part").delete()
        }
        dao.deleteDownload(bookId)
    }

    suspend fun getOfflinePdfFileIfExists(bookId: String): File? = withContext(Dispatchers.IO) {
        val file = File(context.filesDir, "textbooks/$bookId.pdf")
        if (file.exists() && file.length() > 0L) file else null
    }
}
