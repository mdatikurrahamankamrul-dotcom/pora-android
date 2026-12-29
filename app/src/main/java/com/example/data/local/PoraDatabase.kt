package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DownloadedBookEntity::class,
        ReadingProgressEntity::class,
        BookmarkEntity::class,
        NotificationEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class PoraDatabase : RoomDatabase() {
    abstract fun poraDao(): PoraDao

    companion object {
        fun build(context: Context): PoraDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                PoraDatabase::class.java,
                "pora_library.db",
            ).build()
    }
}
