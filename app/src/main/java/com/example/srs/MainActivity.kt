package com.example.srs

import android.content.res.Configuration
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.srs.di.LocalAppContainer
import com.example.srs.domain.utils.ThemeMode
import com.example.srs.ui.navigation.AppNav
import com.example.srs.ui.utils.SrsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as SrsApp).container

        val systemDark =
            (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES
        applyWindowTheme(resolveDark(container.settingsRepository.themeMode.value, systemDark))

        setContent {
            CompositionLocalProvider(LocalAppContainer.provides(container)) {
                val mode by container.settingsRepository.themeMode
                    .collectAsStateWithLifecycle()
                val dark = resolveDark(mode, isSystemInDarkTheme())

                LaunchedEffect(dark) {
                    // запуск побочного эффекта
                    applyWindowTheme(dark)
                }
                SrsTheme(darkTheme = dark) { AppNav() }
            }
        }
    }

    private fun applyWindowTheme(dark: Boolean) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle =
                if (dark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                },
        )
    }
}

private fun resolveDark(
    mode: ThemeMode,
    systemInDark: Boolean,
): Boolean =
    when (mode) {
        ThemeMode.SYSTEM -> systemInDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
