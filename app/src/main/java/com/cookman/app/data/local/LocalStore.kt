package com.cookman.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.cookman.app.data.settings.AppSettings
import com.cookman.app.data.settings.FontScale
import com.cookman.app.data.settings.IngredientStyle
import com.cookman.app.data.settings.ThemeMode
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cookManDataStore: DataStore<Preferences> by preferencesDataStore(name = "cookman_prefs")

/**
 * 本地存储：收藏的菜谱 id、搜索历史、阅读偏好。
 * 菜谱正文本身来自 assets，这里只存引用和小配置。
 */
class LocalStore(private val context: Context) {

    private val favoritesKey = stringSetPreferencesKey("favorite_ids")
    private val historyKey = stringPreferencesKey("search_history")
    private val themeKey = stringPreferencesKey("theme_mode")
    private val fontKey = stringPreferencesKey("font_scale")
    private val ingredientKey = stringPreferencesKey("ingredient_style")
    private val gson = Gson()

    private val historyType = object : TypeToken<List<String>>() {}.type

    val favoriteIds: Flow<Set<String>> = context.cookManDataStore.data.map { prefs ->
        prefs[favoritesKey] ?: emptySet()
    }

    val history: Flow<List<String>> = context.cookManDataStore.data.map { prefs ->
        val raw = prefs[historyKey] ?: return@map emptyList()
        runCatching { gson.fromJson<List<String>>(raw, historyType) }.getOrNull() ?: emptyList()
    }

    val settings: Flow<AppSettings> = context.cookManDataStore.data.map { prefs ->
        AppSettings(
            themeMode = ThemeMode.fromValue(prefs[themeKey]),
            fontScale = FontScale.fromValue(prefs[fontKey]),
            ingredientStyle = IngredientStyle.fromValue(prefs[ingredientKey]),
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.cookManDataStore.edit { it[themeKey] = mode.value }
    }

    suspend fun setFontScale(scale: FontScale) {
        context.cookManDataStore.edit { it[fontKey] = scale.value }
    }

    suspend fun setIngredientStyle(style: IngredientStyle) {
        context.cookManDataStore.edit { it[ingredientKey] = style.value }
    }

    /** 返回 true 表示本次操作后已收藏 */
    suspend fun toggleFavorite(id: String): Boolean {
        var favorite = false
        context.cookManDataStore.edit { prefs ->
            val current = (prefs[favoritesKey] ?: emptySet()).toMutableSet()
            if (current.remove(id)) {
                favorite = false
            } else {
                current.add(id)
                favorite = true
            }
            prefs[favoritesKey] = current
        }
        return favorite
    }

    suspend fun removeFavorite(id: String) {
        context.cookManDataStore.edit { prefs ->
            val current = (prefs[favoritesKey] ?: emptySet()).toMutableSet()
            current.remove(id)
            prefs[favoritesKey] = current
        }
    }

    suspend fun addHistory(keyword: String) {
        val trimmed = keyword.trim()
        if (trimmed.isEmpty()) return
        context.cookManDataStore.edit { prefs ->
            val current = runCatching {
                gson.fromJson<List<String>>(prefs[historyKey], historyType)
            }.getOrNull().orEmpty()
                .filterNot { it.equals(trimmed, ignoreCase = true) }
                .toMutableList()
            current.add(0, trimmed)
            prefs[historyKey] = gson.toJson(current.take(12))
        }
    }

    suspend fun clearHistory() {
        context.cookManDataStore.edit { prefs -> prefs.remove(historyKey) }
    }
}