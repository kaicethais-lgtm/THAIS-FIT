package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "treinotoon_prefs")

data class UserPreferencesState(
    val darkTheme: Boolean = true,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 18,
    val reminderMinute: Int = 30,
    val preferredRoutineName: String = "Treino A · Glúteos & Posteriores",
    val motivationalStyle: String = "Intenso",
    val lastBackupMillis: Long = 0L,
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val PREFERRED_ROUTINE_NAME = stringPreferencesKey("preferred_routine_name")
        val MOTIVATIONAL_STYLE = stringPreferencesKey("motivational_style")
        val LAST_BACKUP_MILLIS = longPreferencesKey("last_backup_millis")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        UserPreferencesState(
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: false,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: 18,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: 30,
            preferredRoutineName = prefs[Keys.PREFERRED_ROUTINE_NAME] ?: "Treino A · Glúteos & Posteriores",
            motivationalStyle = prefs[Keys.MOTIVATIONAL_STYLE] ?: "Intenso",
            lastBackupMillis = prefs[Keys.LAST_BACKUP_MILLIS] ?: 0L,
        )
    }

    suspend fun getSnapshot(): UserPreferencesState = preferencesFlow.first()

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun updateReminder(
        enabled: Boolean,
        hour: Int,
        minute: Int,
        routineName: String,
        motivationalStyle: String,
    ) {
        context.dataStore.edit {
            it[Keys.REMINDER_ENABLED] = enabled
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
            it[Keys.PREFERRED_ROUTINE_NAME] = routineName
            it[Keys.MOTIVATIONAL_STYLE] = motivationalStyle
        }
    }

    suspend fun recordBackupTimestamp(millis: Long) {
        context.dataStore.edit { it[Keys.LAST_BACKUP_MILLIS] = millis }
    }
}
