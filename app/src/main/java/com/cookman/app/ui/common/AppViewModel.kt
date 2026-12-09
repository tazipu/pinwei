package com.cookman.app.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.cookman.app.CookManApp
import com.cookman.app.data.DishRepository

/**
 * 极简依赖注入：所有 ViewModel 只需要一个 DishRepository。
 * 参数量起来之后再换 Hilt，现在没必要为了一个仓库引入注解处理器。
 */
@Composable
inline fun <reified VM : ViewModel> appViewModel(
    crossinline creator: (DishRepository) -> VM,
): VM {
    val repository = (LocalContext.current.applicationContext as CookManApp).repository
    return viewModel(
        factory = viewModelFactory {
            initializer { creator(repository) }
        }
    )
}