package com.bulkpe.bharathi.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "bharathi_preferences")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FONT_SIZE = floatPreferencesKey("font_size")
        val TTS_SPEED = floatPreferencesKey("tts_speed")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val UI_LANGUAGE = stringPreferencesKey("ui_language")
    }

    val themeMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.THEME_MODE] ?: "system"
    }

    val fontSize: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[Keys.FONT_SIZE] ?: 18f
    }

    val ttsSpeed: Flow<Float> = context.dataStore.data.map { prefs ->
        prefs[Keys.TTS_SPEED] ?: 1.0f
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATIONS_ENABLED] ?: true
    }

    val uiLanguage: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.UI_LANGUAGE] ?: "tamil"
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode
        }
    }

    suspend fun setFontSize(size: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_SIZE] = size.coerceIn(14f, 28f)
        }
    }

    suspend fun setTtsSpeed(speed: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TTS_SPEED] = speed.coerceIn(0.5f, 2.0f)
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun setUiLanguage(language: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.UI_LANGUAGE] = language
        }
    }
}
