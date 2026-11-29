package com.bulkpe.bharathi.presentation.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.bulkpe.bharathi.data.model.Poem
import com.bulkpe.bharathi.data.repository.PoemRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SearchViewModel(application: Application) : AndroidViewModel(application) {

    private val poemRepository = PoemRepository(application)

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _results = MutableStateFlow<List<Poem>>(emptyList())
    val results: StateFlow<List<Poem>> = _results.asStateFlow()

    fun updateQuery(newQuery: String) {
        _query.value = newQuery
        if (newQuery.length < 2) {
            _results.value = emptyList()
            return
        }
        val lower = newQuery.lowercase()
        _results.value = poemRepository.getAllPoems().filter { poem ->
            poem.tamilTitle.lowercase().contains(lower) ||
                poem.englishTitle.lowercase().contains(lower) ||
                poem.tamilPoem.lowercase().contains(lower) ||
                poem.categoryEnglish.lowercase().contains(lower) ||
                poem.category.contains(newQuery)
        }
    }
}
