package com.cookman.app.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookman.app.data.DishRepository
import com.cookman.app.data.model.Dish
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch

data class DetailUiState(
    val loading: Boolean = true,
    val dish: Dish? = null,
)

class DetailViewModel(
    private val repository: DishRepository,
    private val dishId: String,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    val isFavorite: StateFlow<Boolean> = repository.favorites
        .map { list -> list.any { it.id == dishId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /** 原料表样式，跟随设置页 */
    val ingredientStyle: StateFlow<com.cookman.app.data.settings.IngredientStyle> = repository.settings
        .map { it.ingredientStyle }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            com.cookman.app.data.settings.IngredientStyle.TABLE,
        )

    init {
        viewModelScope.launch {
            _state.value = DetailUiState(loading = false, dish = repository.detail(dishId))
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch { repository.toggleFavorite(dishId) }
    }
}