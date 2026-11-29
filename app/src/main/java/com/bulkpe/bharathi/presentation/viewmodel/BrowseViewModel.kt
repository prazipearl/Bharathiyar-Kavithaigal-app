package com.bulkpe.bharathi.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.bulkpe.bharathi.data.model.Category
import com.bulkpe.bharathi.data.model.Poem
import com.bulkpe.bharathi.data.repository.PoemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BrowseUiState(
    val categories: List<Category> = emptyList(),
    val categoryCounts: Map<String, Int> = emptyMap(),
    val isLoading: Boolean = true
)

class BrowseViewModel(application: Application) : AndroidViewModel(application) {

    private val poemRepository = PoemRepository(application)

    private val _uiState = MutableStateFlow(BrowseUiState())
    val uiState: StateFlow<BrowseUiState> = _uiState.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        val categories = poemRepository.getCategories()
        val allPoems = poemRepository.getAllPoems()
        val counts = allPoems.groupBy { it.category }.mapValues { it.value.size }
        _uiState.value = BrowseUiState(
            categories = categories,
            categoryCounts = counts,
            isLoading = false
        )
    }

    fun getPoemsForCategory(categoryId: String): List<Poem> {
        return poemRepository.getPoemsByCategory(categoryId)
    }
}
