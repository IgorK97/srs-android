package com.example.srs.data.settings

import android.content.Context
import androidx.core.content.edit
import com.example.srs.domain.contracts.repos.SettingsRepository
import com.example.srs.domain.utils.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** Настройки интерфейса (тема) — это не «данные коллекции», им достаточно SharedPreferences. */
class PrefsSettingsRepository(
    context: Context,
) : SettingsRepository {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    private val theme =
        MutableStateFlow(
            runCatching { ThemeMode.valueOf(prefs.getString("theme", null) ?: "SYSTEM") }
                .getOrDefault(ThemeMode.SYSTEM),
        )
    override val themeMode: Flow<ThemeMode> = theme

    override suspend fun setThemeMode(mode: ThemeMode) {
        prefs.edit { putString("theme", mode.name) }
        theme.value = mode
    }
}
