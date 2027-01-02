package com.yeditepe.lostandfound.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val notifyNewReplies: Boolean = true,
    val notifyAppAnnouncements: Boolean = true
)

interface UserPreferencesRepository {
    val userPreferences: Flow<UserPreferences>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setNotifyNewReplies(enabled: Boolean)
    suspend fun setNotifyAppAnnouncements(enabled: Boolean)
}

private val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "yeditepe_user_preferences"
)

class DataStoreUserPreferencesRepository(
    private val context: Context
) : UserPreferencesRepository {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val NOTIFY_NEW_REPLIES = booleanPreferencesKey("notify_new_replies")
        val NOTIFY_APP_ANNOUNCEMENTS = booleanPreferencesKey("notify_app_announcements")
    }

    override val userPreferences: Flow<UserPreferences> =
        context.userPreferencesDataStore.data.map { prefs ->
            val modeName = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
            val mode = runCatching { ThemeMode.valueOf(modeName) }.getOrDefault(ThemeMode.SYSTEM)
            UserPreferences(
                themeMode = mode,
                notifyNewReplies = prefs[Keys.NOTIFY_NEW_REPLIES] ?: true,
                notifyAppAnnouncements = prefs[Keys.NOTIFY_APP_ANNOUNCEMENTS] ?: true
            )
        }

    override suspend fun setThemeMode(mode: ThemeMode) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    override suspend fun setNotifyNewReplies(enabled: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.NOTIFY_NEW_REPLIES] = enabled
        }
    }

    override suspend fun setNotifyAppAnnouncements(enabled: Boolean) {
        context.userPreferencesDataStore.edit { prefs ->
            prefs[Keys.NOTIFY_APP_ANNOUNCEMENTS] = enabled
        }
    }
}
