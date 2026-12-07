@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.srs.di.AppContainer
import com.example.srs.di.appViewModel
import com.example.srs.domain.utils.ThemeMode
import com.example.srs.ui.components.MenuButton
import com.example.srs.ui.components.SrsTopBar
import com.example.srs.ui.components.ThemeDialog
import com.example.srs.ui.theme.Srs
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val c: AppContainer,
) : ViewModel() {
    val themeMode: StateFlow<ThemeMode> =
        c.settingsRepository.themeMode
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThemeMode.SYSTEM)

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { c.settingsRepository.setThemeMode(mode) }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun SettingsScreen(onMenu: () -> Unit) {
    val vm = appViewModel { SettingsViewModel(it) }
    val mode by vm.themeMode.collectAsStateWithLifecycle()
    val c = Srs.colors
    var showTheme by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = c.background,
        topBar = {
            SrsTopBar(
                title = { Text("Настройки", fontWeight = FontWeight.Bold) },
                navigationIcon = { MenuButton(onMenu) },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().clickable { showTheme = true }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Тема", fontSize = 18.sp, modifier = Modifier.weight(1f))
                Text(
                    when (mode) {
                        ThemeMode.SYSTEM -> "Как в системе"
                        ThemeMode.LIGHT -> "Светлая"
                        ThemeMode.DARK -> "Тёмная"
                    },
                    color = c.onSurfaceVariant,
                )
            }
            HorizontalDivider(color = c.divider)
            Text(
                "В версии MVP данные сохранены только локально.",
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
            HorizontalDivider(color = c.divider)
            Text(
                "Остальные настройки приложения появятся здесь.",
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )
        }
    }
    if (showTheme) {
        ThemeDialog(mode, {
            vm.setTheme(it)
            showTheme = false
        }, { showTheme = false })
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun HelpScreen(onMenu: () -> Unit) {
    val c = Srs.colors
    Scaffold(
        containerColor = c.background,
        topBar = {
            SrsTopBar(
                title = { Text("Справка", fontWeight = FontWeight.Bold) },
                navigationIcon = { MenuButton(onMenu) },
            )
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Как пользоваться", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text(
                "• Нажмите на колоду, чтобы начать повторение. Языковая колода сначала раскрывается — выберите режим «Обычный» или «Язык» и нажмите на неё ещё раз.",
            )
            Text("• Кнопка «+» создаёт колоду или добавляет карточку.")
            Text("• Долгое нажатие в списке карточек включает режим выбора.")
        }
    }
}
