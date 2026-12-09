package com.cookman.app.ui.category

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

data class CategoryUiState(
    val categories: List<DishCategory> = emptyList(),
    /** 已加载的分类页数据，key 是分类中文名 */
    val dishesByLabel: Map<String, List<Dish>> = emptyMap(),
)

class CategoryViewModel(
    private val repository: DishRepository,
    private val initialLabel: String? = null,
) : ViewModel() {

    private val _state = MutableStateFlow(CategoryUiState())
    val state: StateFlow<CategoryUiState> = _state.asStateFlow()

    private val loading = mutableSetOf<String>()

    init {
        viewModelScope.launch {
            val categories = repository.categories()
            _state.update { it.copy(categories = categories) }
            categories.getOrNull(startIndex())?.let { ensureLoaded(it.label) }
        }
    }

    /** 起始页：首页瓷砖进来时定位到指定分类，否则第一个 */
    fun startIndex(): Int {
        val label = initialLabel ?: return 0
        return _state.value.categories.indexOfFirst { it.label == label }.coerceAtLeast(0)
    }

    fun ensureLoaded(label: String) {
        if (_state.value.dishesByLabel.containsKey(label) || !loading.add(label)) return
        viewModelScope.launch {
            val dishes = repository.byCategory(label)
            _state.update { it.copy(dishesByLabel = it.dishesByLabel + (label to dishes)) }
        }
    }

    fun onPageShown(index: Int) {
        _state.value.categories.getOrNull(index)?.let { ensureLoaded(it.label) }
    }
}