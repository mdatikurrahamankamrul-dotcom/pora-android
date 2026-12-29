package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppLanguage
import com.example.domain.model.EducationCategory
import com.example.domain.model.NotificationPreferences
import com.example.domain.model.ThemeMode
import com.example.domain.model.UserProfileState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.poraDataStore: DataStore<Preferences> by preferencesDataStore(name = "pora_prefs")

class PoraPreferencesDataStore(private val context: Context) {

    private object Keys {
        val IS_GUEST = booleanPreferencesKey("is_guest")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val EMAIL = stringPreferencesKey("email")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val PREFERRED_CATEGORY = stringPreferencesKey("preferred_category")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PREF_NEW_BOOKS = booleanPreferencesKey("pref_new_books")
        val PREF_UPDATED_BOOKS = booleanPreferencesKey("pref_updated_books")
        val PREF_NEW_YEAR = booleanPreferencesKey("pref_new_year")
        val PREF_ANNOUNCEMENTS = booleanPreferencesKey("pref_announcements")
        val PREF_DOWNLOAD_COMPLETE = booleanPreferencesKey("pref_download_complete")
        val BACKEND_BASE_URL = stringPreferencesKey("backend_base_url")
    }

    val userProfileFlow: Flow<UserProfileState> = context.poraDataStore.data.map { prefs ->
        val lang = AppLanguage.fromCode(prefs[Keys.APP_LANGUAGE])
        val defaultName = if (lang == AppLanguage.BENGALI) "শিক্ষার্থী (অতিথি)" else "Student (Guest)"
        UserProfileState(
            isGuest = prefs[Keys.IS_GUEST] ?: true,
            displayName = prefs[Keys.DISPLAY_NAME] ?: defaultName,
            email = prefs[Keys.EMAIL] ?: "guest@pora.edu.bd",
            preferredLanguage = lang,
            preferredCategory = EducationCategory.fromId(prefs[Keys.PREFERRED_CATEGORY]),
            themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE]),
            notificationPreferences = NotificationPreferences(
                newTextbooks = prefs[Keys.PREF_NEW_BOOKS] ?: true,
                updatedTextbooks = prefs[Keys.PREF_UPDATED_BOOKS] ?: true,
                newAcademicYear = prefs[Keys.PREF_NEW_YEAR] ?: true,
                announcements = prefs[Keys.PREF_ANNOUNCEMENTS] ?: true,
                downloadCompletion = prefs[Keys.PREF_DOWNLOAD_COMPLETE] ?: true,
            ),
            backendBaseUrl = prefs[Keys.BACKEND_BASE_URL] ?: "",
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.poraDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
        }
    }

    suspend fun setPreferredCategory(category: EducationCategory) {
        context.poraDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_CATEGORY] = category.id
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.poraDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.id
        }
    }

    suspend fun updateProfile(name: String, email: String, isGuest: Boolean) {
        context.poraDataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = name.trim()
            prefs[Keys.EMAIL] = email.trim()
            prefs[Keys.IS_GUEST] = isGuest
        }
    }

    suspend fun updateNotificationPrefs(update: (NotificationPreferences) -> NotificationPreferences) {
        context.poraDataStore.edit { prefs ->
            val current = NotificationPreferences(
                newTextbooks = prefs[Keys.PREF_NEW_BOOKS] ?: true,
                updatedTextbooks = prefs[Keys.PREF_UPDATED_BOOKS] ?: true,
                newAcademicYear = prefs[Keys.PREF_NEW_YEAR] ?: true,
                announcements = prefs[Keys.PREF_ANNOUNCEMENTS] ?: true,
                downloadCompletion = prefs[Keys.PREF_DOWNLOAD_COMPLETE] ?: true,
            )
            val next = update(current)
            prefs[Keys.PREF_NEW_BOOKS] = next.newTextbooks
            prefs[Keys.PREF_UPDATED_BOOKS] = next.updatedTextbooks
            prefs[Keys.PREF_NEW_YEAR] = next.newAcademicYear
            prefs[Keys.PREF_ANNOUNCEMENTS] = next.announcements
            prefs[Keys.PREF_DOWNLOAD_COMPLETE] = next.downloadCompletion
        }
    }

    suspend fun setBackendBaseUrl(url: String) {
        context.poraDataStore.edit { prefs ->
            prefs[Keys.BACKEND_BASE_URL] = url.trim()
        }
    }
}
