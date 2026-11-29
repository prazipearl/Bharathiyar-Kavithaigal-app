package com.bulkpe.bharathi.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bulkpe.bharathi.data.local.AppDatabase
import com.bulkpe.bharathi.data.repository.ReadingStreakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class StreakUiState(
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val totalDays: Int = 0,
    val readingDates: List<String> = emptyList(),
    val isLoading: Boolean = true
)

class ReadingStreakViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ReadingStreakRepository

    private val _uiState = MutableStateFlow(StreakUiState())
    val uiState: StateFlow<StreakUiState> = _uiState.asStateFlow()

    init {
        val db = AppDatabase.getInstance(application)
        repository = ReadingStreakRepository(db.readingHistoryDao())
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            repository.getCurrentStreak().collectLatest { current ->
                _uiState.value = _uiState.value.copy(currentStreak = current)
            }
        }
        viewModelScope.launch {
            repository.getLongestStreak().collectLatest { longest ->
                _uiState.value = _uiState.value.copy(longestStreak = longest)
            }
        }
        viewModelScope.launch {
            repository.getTotalDays().collectLatest { total ->
                _uiState.value = _uiState.value.copy(totalDays = total, isLoading = false)
            }
        }
        viewModelScope.launch {
            repository.getReadingDates().collectLatest { dates ->
                _uiState.value = _uiState.value.copy(readingDates = dates)
            }
        }
    }
}
