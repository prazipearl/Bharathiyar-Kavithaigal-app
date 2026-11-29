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

data class FavoritesUiState(
    val favoritePoems: List<Poem> = emptyList(),
    val isLoading: Boolean = true
)

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {

    private val poemRepository = PoemRepository(application)
    private val favoriteRepository: FavoriteRepository

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        val db = AppDatabase.getInstance(application)
        favoriteRepository = FavoriteRepository(db.favoriteDao())
        loadFavorites()
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            favoriteRepository.getFavoriteIds().collectLatest { ids ->
                val poems = ids.mapNotNull { poemRepository.getPoemById(it) }
                _uiState.value = FavoritesUiState(
                    favoritePoems = poems,
                    isLoading = false
                )
            }
        }
    }

    fun toggleFavorite(poemId: Int) {
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(poemId)
        }
    }
}
