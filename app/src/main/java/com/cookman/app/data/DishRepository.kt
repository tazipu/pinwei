package com.cookman.app.data

import android.content.Context
import com.cookman.app.data.local.LocalStore
import com.cookman.app.data.model.Dish
import com.cookman.app.data.model.DishCategory
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * 菜谱仓库：数据全部来自 assets/dishes.json（开源项目 HowToCook 的中餐菜谱），
 * 首次访问时解析一次并常驻内存，之后所有查询都是本地操作，没有网络请求。
 */
class DishRepository(
    private val context: Context,
    private val store: LocalStore,
) {

    private val gson = Gson()
    private val loadMutex = Mutex()

    @Volatile
    private var dishes: List<Dish>? = null

    val history: Flow<List<String>> = store.history

    val settings: Flow<com.cookman.app.data.settings.AppSettings> = store.settings

    suspend fun setThemeMode(mode: com.cookman.app.data.settings.ThemeMode) = store.setThemeMode(mode)

    suspend fun setFontScale(scale: com.cookman.app.data.settings.FontScale) = store.setFontScale(scale)

    suspend fun setIngredientStyle(style: com.cookman.app.data.settings.IngredientStyle) =
        store.setIngredientStyle(style)

    val favorites: Flow<List<Dish>> = combine(store.favoriteIds, allDishesFlow()) { ids, all ->
        all.filter { it.id in ids }
    }

    suspend fun all(): List<Dish> {
        dishes?.let { return it }
        return loadMutex.withLock {
            dishes ?: loadFromAssets().also { dishes = it }
        }
    }

    private fun allDishesFlow(): Flow<List<Dish>> = kotlinx.coroutines.flow.flow {
        emit(all())
    }

    private suspend fun loadFromAssets(): List<Dish> = withContext(Dispatchers.IO) {
        runCatching {
            val json = context.assets.open("dishes.json").bufferedReader().use { it.readText() }
            val type = object : TypeToken<List<Dish>>() {}.type
            gson.fromJson<List<Dish>>(json, type).orEmpty()
        }.getOrDefault(emptyList())
    }

    suspend fun categories(): List<DishCategory> {
        val order = listOf("荤菜", "素菜", "主食", "水产", "汤羹", "早餐", "甜点", "饮品", "半成品", "调料")
        val grouped = all().groupingBy { it.categoryLabel }.eachCount()
        return grouped.entries
            .sortedBy { entry -> order.indexOf(entry.key).let { if (it < 0) order.size else it } }
            .map { DishCategory(it.key, it.value) }
    }

    suspend fun byCategory(label: String): List<Dish> = all().filter { it.categoryLabel == label }

    suspend fun random(count: Int): List<Dish> = all().shuffled().take(count)

    suspend fun detail(id: String): Dish? = all().firstOrNull { it.id == id }

    suspend fun search(keyword: String): List<Dish> {
        val key = keyword.trim().lowercase()
        if (key.isEmpty()) return emptyList()
        val all = all()
        val nameHits = all.filter { it.name.lowercase().contains(key) }
        val otherHits = all.filter {
            it.name.lowercase().contains(key).not() && it.searchIndex.contains(key)
        }
        return nameHits + otherHits
    }

    suspend fun toggleFavorite(id: String): Boolean = store.toggleFavorite(id)

    suspend fun removeFavorite(id: String) = store.removeFavorite(id)

    suspend fun addHistory(keyword: String) = store.addHistory(keyword)

    suspend fun clearHistory() = store.clearHistory()
}