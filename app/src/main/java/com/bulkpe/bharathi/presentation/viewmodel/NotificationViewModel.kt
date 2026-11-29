package com.bulkpe.bharathi.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bulkpe.bharathi.data.local.PreferencesManager
import com.bulkpe.bharathi.data.model.Poem
import com.bulkpe.bharathi.data.repository.PoemRepository
import com.bulkpe.bharathi.services.notifications.NotificationScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotificationUiState(
    val todayPoem: Poem? = null,
    val tomorrowPoem: Poem? = null,
    val isLoading: Boolean = true
)

class NotificationViewModel(application: Application) : AndroidViewModel(application) {

    private val poemRepository = PoemRepository(application)
    private val preferencesManager = PreferencesManager(application)

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    val notificationsEnabled: StateFlow<Boolean> = preferencesManager.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    init {
        loadPoemPreviews()
    }

    private fun loadPoemPreviews() {
        viewModelScope.launch {
            val today = poemRepository.getDailyPoem()
            val tomorrow = poemRepository.getTomorrowPoem()
            _uiState.value = NotificationUiState(
                todayPoem = today,
                tomorrowPoem = tomorrow,
                isLoading = false
            )
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setNotificationsEnabled(enabled)
            val context = getApplication<Application>()
            if (enabled) {
                NotificationScheduler.scheduleDailyNotification(context)
            } else {
                NotificationScheduler.cancelDailyNotification(context)
            }
        }
    }
}
