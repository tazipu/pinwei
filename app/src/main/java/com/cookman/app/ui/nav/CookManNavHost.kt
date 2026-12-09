package com.cookman.app.ui.nav

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cookman.app.ui.about.AboutScreen
import com.cookman.app.ui.category.CategoryScreen
import com.cookman.app.ui.category.CategoryViewModel
import com.cookman.app.ui.common.appViewModel
import com.cookman.app.ui.detail.DetailScreen
import com.cookman.app.ui.detail.DetailViewModel
import com.cookman.app.ui.favorite.FavoriteScreen
import com.cookman.app.ui.favorite.FavoriteViewModel
import com.cookman.app.ui.home.HomeScreen
import com.cookman.app.ui.home.HomeViewModel
import com.cookman.app.ui.search.SearchScreen
import com.cookman.app.ui.search.SearchViewModel
import com.cookman.app.ui.settings.SettingsScreen
import com.cookman.app.ui.settings.SettingsViewModel

private object Routes {
    const val HOME = "home"

    /** 底部 Tab 的分类总览 */
    const val CATEGORY = "category"

    /** 首页分类入口进来的指定分类页，独立于 Tab，避免和 saveState 打架 */
    const val CATEGORY_WITH_LABEL = "category/{label}"
    const val FAVORITE = "favorite"
    const val SETTINGS = "settings"
    const val SEARCH = "search"
    const val DETAIL = "detail/{id}"
    const val ABOUT = "about"

    fun category(label: String) = "category/" + android.net.Uri.encode(label)
    fun detail(id: String) = "detail/$id"
}

/** 两次导航（或两次返回）之间的最小间隔，挡住连点造成的重复压栈与多弹一页 */
private const val NAV_GUARD_MS = 350L

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.HOME, "首页", Icons.Filled.Home),
    TabItem(Routes.CATEGORY, "分类", Icons.AutoMirrored.Filled.List),
    TabItem(Routes.FAVORITE, "收藏", Icons.Filled.FavoriteBorder),
    TabItem(Routes.SETTINGS, "设置", Icons.Filled.Settings),
)

@Composable
fun CookManNavHost(navController: NavHostController = rememberNavController()) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBar = tabs.any { tab -> currentRoute?.startsWith(tab.route) == true }

    // 0 号元素存上一次导航/返回的时间戳，单元素数组避免额外 recomposition
    val guard = remember { longArrayOf(0L) }

    fun guarded(action: () -> Unit) {
        val now = SystemClock.elapsedRealtime()
        if (now - guard[0] < NAV_GUARD_MS) return
        guard[0] = now
        action()
    }

    fun open(route: String, options: NavOptionsBuilder.() -> Unit = {}) {
        guarded {
            navController.navigate(route) {
                launchSingleTop = true
                options()
            }
        }
    }

    val goBack: () -> Unit = { guarded { navController.popBackStack() } }

    // 非首页统一走防抖返回：连按两下返回不会把首页也弹掉退出应用
    BackHandler(enabled = currentRoute != null && currentRoute != Routes.HOME) { goBack() }

    Scaffold(
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        val selected = currentRoute?.startsWith(tab.route) == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    open(tab.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                // 有底部栏时它自己吃掉导航栏 inset，这里只补状态栏；
                // 全屏页面（详情/搜索/关于）两边都要补，否则会压到状态栏和手势条
                .then(
                    if (showBar) {
                        Modifier.statusBarsPadding()
                    } else {
                        Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                    }
                ),
        ) {
            composable(Routes.HOME) {
                val vm = appViewModel { HomeViewModel(it) }
                HomeScreen(
                    viewModel = vm,
                    onOpenSearch = { open(Routes.SEARCH) },
                    onOpenCategory = { label -> open(Routes.category(label)) },
                    onOpenDetail = { id -> open(Routes.detail(id)) },
                    onOpenAbout = { open(Routes.ABOUT) },
                )
            }

            // Tab 里的分类总览：进入时停在第 1 个分类，可左右滑动翻页
            composable(Routes.CATEGORY) {
                val vm = appViewModel { CategoryViewModel(it) }
                CategoryScreen(
                    viewModel = vm,
                    onOpenDetail = { id -> open(Routes.detail(id)) },
                )
            }

            // 首页瓷砖进来的指定分类：起始页落在该分类，其余分类照样能滑过去
            composable(Routes.CATEGORY_WITH_LABEL) { entry ->
                val label = entry.arguments?.getString("label")
                val vm = appViewModel { CategoryViewModel(it, label) }
                CategoryScreen(
                    viewModel = vm,
                    onOpenDetail = { id -> open(Routes.detail(id)) },
                )
            }

            composable(Routes.FAVORITE) {
                val vm = appViewModel { FavoriteViewModel(it) }
                FavoriteScreen(
                    viewModel = vm,
                    onOpenDetail = { id -> open(Routes.detail(id)) },
                )
            }

            composable(Routes.SEARCH) {
                val vm = appViewModel { SearchViewModel(it) }
                SearchScreen(
                    viewModel = vm,
                    onBack = goBack,
                    onOpenDetail = { id -> open(Routes.detail(id)) },
                )
            }

            composable(Routes.DETAIL) { entry ->
                val id = entry.arguments?.getString("id").orEmpty()
                val vm = appViewModel { DetailViewModel(it, id) }
                DetailScreen(viewModel = vm, onBack = goBack)
            }

            composable(Routes.ABOUT) {
                AboutScreen(onBack = goBack)
            }

            composable(Routes.SETTINGS) {
                val vm = appViewModel { SettingsViewModel(it) }
                SettingsScreen(
                    viewModel = vm,
                    onOpenAbout = { open(Routes.ABOUT) },
                )
            }
        }
    }
}