package com.cookman.app

import android.app.Application
import com.cookman.app.data.DishRepository
import com.cookman.app.data.local.LocalStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CookManApp : Application() {

    lateinit var repository: DishRepository
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        instance = this
        repository = DishRepository(
            context = applicationContext,
            store = LocalStore(applicationContext),
        )
        // 后台先把 assets 里的菜谱解析好，首页打开就是秒出
        appScope.launch { repository.all() }
    }

    companion object {
        lateinit var instance: CookManApp
            private set
    }
}