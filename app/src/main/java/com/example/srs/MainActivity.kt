package com.example.srs

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.srs.di.LocalAppContainer
import com.example.srs.domain.utils.ThemeMode
import com.example.srs.ui.navigation.AppNav
import com.example.srs.ui.theme.SrsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        val container = (application as SrsApp).container
        setContent {
            CompositionLocalProvider(LocalAppContainer provides container) {
                val mode by container.settingsRepository.themeMode
                    .collectAsStateWithLifecycle(initialValue = ThemeMode.SYSTEM)
                val dark =
                    when (mode) {
                        ThemeMode.SYSTEM -> isSystemInDarkTheme()
                        ThemeMode.LIGHT -> false
                        ThemeMode.DARK -> true
                    }
                SrsTheme(darkTheme = dark) { AppNav() }
            }
        }
    }
}
