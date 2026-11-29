package com.bulkpe.bharathi.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bulkpe.bharathi.data.local.PreferencesManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencesManager = PreferencesManager(application)

    val themeMode: StateFlow<String> = preferencesManager.themeMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "system")

    val fontSize: StateFlow<Float> = preferencesManager.fontSize
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 18f)

    val ttsSpeed: StateFlow<Float> = preferencesManager.ttsSpeed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    val notificationsEnabled: StateFlow<Boolean> = preferencesManager.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val uiLanguage: StateFlow<String> = preferencesManager.uiLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "tamil")

    fun setThemeMode(mode: String) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun setFontSize(size: Float) {
        viewModelScope.launch { preferencesManager.setFontSize(size) }
    }

    fun setTtsSpeed(speed: Float) {
        viewModelScope.launch { preferencesManager.setTtsSpeed(speed) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setNotificationsEnabled(enabled) }
    }

    fun setUiLanguage(language: String) {
        viewModelScope.launch { preferencesManager.setUiLanguage(language) }
    }
}
