package com.cookman.app.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookman.app.data.DishRepository
import com.cookman.app.data.model.Dish
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SearchUiState(
    val keyword: String = "",
    val results: List<Dish> = emptyList(),
    val searching: Boolean = false,
)

class SearchViewModel(private val repository: DishRepository) : ViewModel() {

    private val _state = MutableStateFlow(SearchUiState())
    val state: StateFlow<SearchUiState> = _state.asStateFlow()

    val history: StateFlow<List<String>> = repository.history
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private var job: Job? = null

    fun onKeywordChange(text: String) {
        _state.update { it.copy(keyword = text) }
        job?.cancel()
        if (text.isBlank()) {
            _state.update { it.copy(results = emptyList(), searching = false) }
            return
        }
        _state.update { it.copy(searching = true) }
        job = viewModelScope.launch {
            delay(180)
            val found = repository.search(text)
            _state.update { it.copy(results = found, searching = false) }
        }
    }

    fun submit(keyword: String) {
        if (keyword.isBlank()) return
        onKeywordChange(keyword)
        viewModelScope.launch { repository.addHistory(keyword.trim()) }
    }

    fun clearHistory() {
        viewModelScope.launch { repository.clearHistory() }
    }
}