package com.example.srs.domain.contracts.repos

import com.example.srs.domain.utils.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    // Flow - холодный, запускается только при использовании-подписке,
    // значения не хранит, начальное значение не требует.
    // StateFlow - горячий, хранит последнее значение в value
    val themeMode: StateFlow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    val lastStudiedDeckId: Flow<String?>

    suspend fun setLastStudiedDeckId(id: String)
}
