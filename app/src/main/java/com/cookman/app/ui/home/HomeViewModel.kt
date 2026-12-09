package com.cookman.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookman.app.data.DishRepository
import com.cookman.app.data.model.Dish
import com.cookman.app.data.model.DishCategory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val loading: Boolean = true,
    val categories: List<DishCategory> = emptyList(),
    val recommends: List<Dish> = emptyList(),
    val total: Int = 0,
)

class HomeViewModel(private val repository: DishRepository) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            val categories = repository.categories()
            val all = repository.all()
            _state.update {
                it.copy(
                    loading = false,
                    categories = categories,
                    recommends = all.shuffled().take(4),
                    total = all.size,
                )
            }
        }
    }

    fun shuffle() {
        viewModelScope.launch {
            _state.update { it.copy(recommends = repository.random(4)) }
        }
    }
}