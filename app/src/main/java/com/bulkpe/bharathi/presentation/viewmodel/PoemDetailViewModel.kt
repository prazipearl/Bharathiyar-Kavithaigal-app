package com.bulkpe.bharathi.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.bulkpe.bharathi.data.local.AppDatabase
import com.bulkpe.bharathi.data.local.PreferencesManager
import com.bulkpe.bharathi.data.model.Poem
import com.bulkpe.bharathi.data.repository.FavoriteRepository
import com.bulkpe.bharathi.data.repository.PoemRepository
import com.bulkpe.bharathi.data.repository.ReadingStreakRepository
import com.bulkpe.bharathi.services.tts.TtsManager
import com.bulkpe.bharathi.services.tts.TtsStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PoemDetailUiState(
    val poem: Poem? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true
)

class PoemDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val poemRepository = PoemRepository(application)
    private val favoriteRepository: FavoriteRepository
    private val readingStreakRepository: ReadingStreakRepository
    private val preferencesManager = PreferencesManager(application)
    val ttsManager = TtsManager(application)

    private val _uiState = MutableStateFlow(PoemDetailUiState())
    val uiState: StateFlow<PoemDetailUiState> = _uiState.asStateFlow()
    val ttsStatus: StateFlow<TtsStatus> = ttsManager.status

    val fontSize: StateFlow<Float> = preferencesManager.fontSize
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 18f)

    val ttsSpeed: StateFlow<Float> = preferencesManager.ttsSpeed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1.0f)

    init {
        val db = AppDatabase.getInstance(application)
        favoriteRepository = FavoriteRepository(db.favoriteDao())
        readingStreakRepository = ReadingStreakRepository(db.readingHistoryDao())

        viewModelScope.launch {
            ttsSpeed.collectLatest { speed ->
                ttsManager.setSpeechRate(speed)
            }
        }
    }

    fun loadPoem(poemId: Int) {
        viewModelScope.launch {
            val poem = poemRepository.getPoemById(poemId)
            _uiState.value = _uiState.value.copy(poem = poem, isLoading = false)

            if (poem != null) {
                readingStreakRepository.recordReading(poem.id)

                favoriteRepository.isFavorite(poem.id).collectLatest { isFav ->
                    _uiState.value = _uiState.value.copy(isFavorite = isFav)
                }
            }
        }
    }

    fun toggleFavorite() {
        val poem = _uiState.value.poem ?: return
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(poem.id)
        }
    }

    fun speakPoem() {
        val poem = _uiState.value.poem ?: return
        ttsManager.speakTamil(poem.tamilPoem)
    }

    fun speakTamilExplanation() {
        val poem = _uiState.value.poem ?: return
        ttsManager.speakTamilExplanation(poem.tamilExplanation)
    }

    fun speakEnglishExplanation() {
        val poem = _uiState.value.poem ?: return
        ttsManager.speakEnglish(poem.englishExplanation)
    }

    fun speakAll() {
        val poem = _uiState.value.poem ?: return
        ttsManager.speakAll(poem.tamilPoem, poem.tamilExplanation, poem.englishExplanation)
    }

    fun pauseTts() = ttsManager.pause()
    fun resumeTts() = ttsManager.resume()
    fun stopTts() = ttsManager.stop()

    override fun onCleared() {
        super.onCleared()
        ttsManager.shutdown()
    }
}
