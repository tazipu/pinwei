package com.cookman.app.data.model

/**
 * 一道中餐菜谱，字段与 tools/fetch_dishes.py 生成的 assets/dishes.json 一一对应。
 */
data class Dish(
    val id: String,
    val name: String,
    val category: String,
    val categoryLabel: String,
    val difficulty: Int,
    val calories: String,
    val description: String,
    val ingredients: List<String>,
    val amounts: List<String>,
    val steps: List<String>,
    val tips: List<String>,
) {
    val difficultyStars: String get() = "★".repeat(difficulty.coerceIn(0, 5))

    /** 搜索用的小写索引，避免每次比较都拼字符串 */
    val searchIndex: String by lazy {
        buildString {
            append(name.lowercase())
            append(' ')
            append(categoryLabel.lowercase())
            append(' ')
            append(ingredients.joinToString(" ").lowercase())
        }
    }
}

/** 分类概览 */
data class DishCategory(
    val label: String,
    val count: Int,
)