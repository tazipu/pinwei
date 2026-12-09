package com.cookman.app.data.settings

/** 主题模式 */
enum class ThemeMode(val value: String, val label: String) {
    SYSTEM("system", "跟随系统"),
    LIGHT("light", "浅色"),
    DARK("dark", "深色");

    companion object {
        fun fromValue(value: String?): ThemeMode = entries.firstOrNull { it.value == value } ?: SYSTEM
    }
}

/** 阅读字号档位，作用在 sp 上，dp 布局不变 */
enum class FontScale(val value: String, val scale: Float, val label: String) {
    SMALL("small", 0.9f, "小"),
    NORMAL("normal", 1f, "标准"),
    LARGE("large", 1.15f, "大");

    companion object {
        fun fromValue(value: String?): FontScale = entries.firstOrNull { it.value == value } ?: NORMAL
    }
}

/** 原料表样式 */
enum class IngredientStyle(val value: String, val label: String) {
    TABLE("table", "左右对照"),
    STACKED("stacked", "名称在上");

    companion object {
        fun fromValue(value: String?): IngredientStyle = entries.firstOrNull { it.value == value } ?: TABLE
    }
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontScale: FontScale = FontScale.NORMAL,
    val ingredientStyle: IngredientStyle = IngredientStyle.TABLE,
)