package com.example.assgn1_app.userPreferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class AppPreferences(
    val userName: String = "",
    val isDarkModeEnabled: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val autoAddFavoritesToCalendar: Boolean = false
)

class AppStorage(private val context: Context) {
    companion object {
        private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_storage")
        private object PreferenceKeys {
            val USERNAME = stringPreferencesKey("userName")
            val DARK_MODE = booleanPreferencesKey("darkMode")
            val NOTIFICATIONS = booleanPreferencesKey("notifications")
            val AUTO_ADD_CALENDAR = booleanPreferencesKey("autoAddCalendar")
        }
    }

    val appPreferencesFlow: Flow<AppPreferences> =
        context.dataStore.data.map { prefs ->
            val userName = prefs[PreferenceKeys.USERNAME] ?: ""
            val darkMode = prefs[PreferenceKeys.DARK_MODE] ?: false
            val notifications = prefs[PreferenceKeys.NOTIFICATIONS] ?: true
            val autoAddCalendar = prefs[PreferenceKeys.AUTO_ADD_CALENDAR] ?: false
            AppPreferences(userName, darkMode, notifications, autoAddCalendar)
        }

    suspend fun saveUserName(username: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferenceKeys.USERNAME] = username
        }
    }

    suspend fun saveDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferenceKeys.DARK_MODE] = enabled
        }
    }

    suspend fun saveNotifications(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferenceKeys.NOTIFICATIONS] = enabled
        }
    }

    suspend fun saveAutoAddCalendar(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferenceKeys.AUTO_ADD_CALENDAR] = enabled
        }
    }
}
