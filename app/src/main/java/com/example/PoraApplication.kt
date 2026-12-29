package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.data.local.PoraDatabase
import com.example.data.local.PoraPreferencesDataStore
import com.example.data.repository.DownloadManagerRepository
import com.example.data.repository.TextbookRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    private val database: PoraDatabase = PoraDatabase.build(context)
    val preferencesDataStore: PoraPreferencesDataStore = PoraPreferencesDataStore(context)
    val downloadRepository: DownloadManagerRepository =
        DownloadManagerRepository(context.applicationContext, database.poraDao())
    val textbookRepository: TextbookRepository = TextbookRepository(
        context = context.applicationContext,
        dao = database.poraDao(),
        preferences = preferencesDataStore,
        downloadRepo = downloadRepository,
    )
}

class PoraApplication : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        createNotificationChannels()
        appScope.launch {
            container.textbookRepository.seedInitialNotificationsIfNeeded()
        }
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val downloadChannel = NotificationChannel(
                CHANNEL_DOWNLOADS,
                "Textbook Downloads",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Notifications when textbook PDF downloads complete"
            }
            val updatesChannel = NotificationChannel(
                CHANNEL_UPDATES,
                "Curriculum & Announcements",
                NotificationManager.IMPORTANCE_LOW,
            ).apply {
                description = "2027 academic year updates and curriculum announcements"
            }
            nm.createNotificationChannels(listOf(downloadChannel, updatesChannel))
        }
    }

    companion object {
        const val CHANNEL_DOWNLOADS = "pora_downloads"
        const val CHANNEL_UPDATES = "pora_updates"
    }
}
