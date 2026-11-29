package com.bulkpe.bharathi.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bulkpe.bharathi.data.local.AppDatabase
import com.bulkpe.bharathi.data.model.Poem
import com.bulkpe.bharathi.data.repository.FavoriteRepository
import com.bulkpe.bharathi.data.repository.PoemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

data class HomeUiState(
    val dailyPoem: Poem? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
    val greeting: String = "",
    val greetingEnglish: String = ""
)

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val poemRepository = PoemRepository(application)
    private val favoriteRepository: FavoriteRepository

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        val db = AppDatabase.getInstance(application)
        favoriteRepository = FavoriteRepository(db.favoriteDao())
        loadDailyPoem()
    }

    private fun loadDailyPoem() {
        viewModelScope.launch {
            val poem = poemRepository.getDailyPoem()
            val (tamilGreeting, englishGreeting) = getGreeting()
            _uiState.value = _uiState.value.copy(
                dailyPoem = poem,
                greeting = tamilGreeting,
                greetingEnglish = englishGreeting,
                isLoading = false
            )

            if (poem != null) {
                favoriteRepository.isFavorite(poem.id).collectLatest { isFav ->
                    _uiState.value = _uiState.value.copy(isFavorite = isFav)
                }
            }
        }
    }

    fun toggleFavorite() {
        val poem = _uiState.value.dailyPoem ?: return
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(poem.id)
        }
    }

    private fun getGreeting(): Pair<String, String> {
        val hour = java.time.LocalTime.now().hour
        return when {
            hour < 12 -> "காலை வணக்கம்! ☀️" to "Good Morning! ☀️"
            hour < 17 -> "மதிய வணக்கம்! 🌤️" to "Good Afternoon! 🌤️"
            else -> "மாலை வணக்கம்! 🌙" to "Good Evening! 🌙"
        }
    }
}
