package com.example.srs.domain.contracts.repos

import com.example.srs.domain.utils.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)

    val lastStudiedDeckId: Flow<String?>

    suspend fun setLastStudiedDeckId(id: String)
}
