package com.example.srs.domain.contracts.repos

import com.example.srs.domain.utils.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface SettingsRepository {
    val themeMode: StateFlow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    val lastStudiedDeckId: Flow<String?>

    suspend fun setLastStudiedDeckId(id: String)
}
