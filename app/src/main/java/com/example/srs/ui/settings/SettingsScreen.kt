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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.srs.di.LocalAppContainer
import com.example.srs.domain.utils.ThemeMode
import com.example.srs.ui.components.MenuButton
import com.example.srs.ui.components.SrsTopBar
import com.example.srs.ui.components.ThemeDialog
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun SettingsScreen(onMenu: () -> Unit) {
    val container = LocalAppContainer.current
    val vm: SettingsViewModel = viewModel(factory = viewModelFactory { initializer { SettingsViewModel(container) } })
    val mode = vm.themeMode.collectAsStateWithLifecycle()
    val c = LocalSrsColors.current
    val showTheme = remember { mutableStateOf(false) }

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
                Modifier.fillMaxWidth().clickable { showTheme.value = true }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Тема", fontSize = 18.sp, modifier = Modifier.weight(1f))
                Text(
                    when (mode.value) {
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
    if (showTheme.value) {
        ThemeDialog(mode.value, {
            vm.setTheme(it)
            showTheme.value = false
        }, { showTheme.value = false })
    }
}
