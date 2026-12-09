package com.cookman.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cookman.app.data.DishRepository
import com.cookman.app.data.settings.AppSettings
import com.cookman.app.data.settings.FontScale
import com.cookman.app.data.settings.IngredientStyle
import com.cookman.app.data.settings.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repository: DishRepository) : ViewModel() {

    val settings: StateFlow<AppSettings> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppSettings())

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { repository.setThemeMode(mode) }
    }

    fun setFontScale(scale: FontScale) {
        viewModelScope.launch { repository.setFontScale(scale) }
    }

    fun setIngredientStyle(style: IngredientStyle) {
        viewModelScope.launch { repository.setIngredientStyle(style) }
    }
}