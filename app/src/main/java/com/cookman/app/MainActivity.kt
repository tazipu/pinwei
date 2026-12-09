package com.cookman.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cookman.app.data.settings.AppSettings
import com.cookman.app.data.settings.ThemeMode
import com.cookman.app.ui.nav.CookManNavHost
import com.cookman.app.ui.theme.CookManTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val repository = (application as CookManApp).repository

        setContent {
            val settings by repository.settings.collectAsStateWithLifecycle(
                initialValue = AppSettings(),
            )
            val dark = when (settings.themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            CookManTheme(
                darkTheme = dark,
                fontScale = settings.fontScale.scale,
            ) {
                CookManNavHost()
            }
        }
    }
}