package com.example.srs.ui.deckSettings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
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
import com.example.srs.domain.models.Deck
import com.example.srs.domain.utils.DeckType
import com.example.srs.ui.components.BackButton
import com.example.srs.ui.components.ConfirmDialog
import com.example.srs.ui.components.LanguagePickerDialog
import com.example.srs.ui.components.SectionHeader
import com.example.srs.ui.components.SegmentOption
import com.example.srs.ui.components.SegmentedToggle
import com.example.srs.ui.components.SrsTopBar
import com.example.srs.ui.deckSettings.components.ActionRow
import com.example.srs.ui.deckSettings.components.StepperRow
import com.example.srs.ui.deckSettings.components.SwitchRow
import com.example.srs.ui.utils.LocalSrsColors
import kotlinx.coroutines.launch

@Composable
fun DeckSettingsScreen(
    deckId: String,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: DeckSettingsViewModel =
        viewModel(
            factory =
                viewModelFactory {
                    initializer {
                        DeckSettingsViewModel(
                            container,
                            deckId,
                        )
                    }
                },
        )
    val deck = vm.deck.collectAsStateWithLifecycle()
    val c = LocalSrsColors.current
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val pickLang = remember { mutableStateOf(false) }
    val confirmReset = remember { mutableStateOf(false) }
    val confirmDelete =
        remember { mutableStateOf(false) }

    val d: Deck? = deck.value
    if (d == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else {
        Scaffold(
            containerColor = c.background,
            snackbarHost = { SnackbarHost(snack) },
            topBar = {
                SrsTopBar(
                    title = { Text("Настройки колоды", fontWeight = FontWeight.Bold) },
                    navigationIcon = { BackButton(onBack) },
                    actions = {
                        IconButton(onClick = { vm.save(onBack) }) {
                            Icon(
                                Icons.Default.Check,
                                "Сохранить",
                            )
                        }
                    },
                )
            },
        )
        { padding ->
            Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
                SectionHeader("Основное")
                OutlinedTextField(
                    value = d.name,
                    onValueChange = { v -> vm.edit { it.copy(name = v) } },
                    label = { Text("Название") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                )
                Text(
                    "Тип колоды",
                    color = c.onSurfaceVariant,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp),
                )
                SegmentedToggle(
                    options =
                        listOf(
                            SegmentOption("Обычная", Icons.Default.Style),
                            SegmentOption("Языковая", Icons.Default.Language),
                        ),
                    selectedIndex = if (d.type == DeckType.REGULAR) 0 else 1,
                    onSelect = {
//                        vm.setType(if (it == 0) DeckType.REGULAR else DeckType.LANGUAGE)
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(48.dp),
                )

                if (d.type == DeckType.LANGUAGE) {
                    SectionHeader("Язык")
                    Row(
                        Modifier.fillMaxWidth().clickable { pickLang.value = true }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Язык колоды", fontSize = 18.sp, modifier = Modifier.weight(1f))
                        Text(
                            d.language?.displayName ?: "—",
                            color = c.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            null,
                            tint = c.onSurfaceVariant,
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth().background(c.selected).padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Info,
                            null,
                            tint = c.actionText,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Изучаемый язык всегда на лицевой стороне карточки.",
                            color = c.onSurfaceVariant,
                            fontSize = 14.sp,
                        )
                    }
                    SwitchRow(
                        "Автогенерация транскрипции (IPA)",
                        "Создаётся автоматически, можно править",
                        d.configuration.ipaEnabled,
                    ) { v ->
                        vm.edit { deck ->
                            deck.copy(
                                configuration = deck.configuration.copy(ipaEnabled = v),
                            )
                        }
                    }
                    ActionRow(Icons.Default.Refresh, "Создать IPA для всех карточек", c.actionText) {
                        vm.generateIpaForAll { n -> scope.launch { snack.showSnackbar("Создано транскрипций: $n") } }
                    }
                }

                SectionHeader("Лимиты на день")
                StepperRow(
                    "Новых карточек",
                    d.configuration.newPerDay,
                    step = 5,
                    min = 0,
                    max = 500,
                ) { v ->
                    vm.edit { it.copy(configuration = it.configuration.copy(newPerDay = v)) }
                }
                StepperRow(
                    "Повторений",
                    d.configuration.reviewsPerDay,
                    step = 50,
                    min = 0,
                    max = 9999,
                ) { v ->
                    vm.edit { it.copy(configuration = it.configuration.copy(reviewsPerDay = v)) }
                }

                SectionHeader("Действия")
                ActionRow(
                    Icons.Default.Restore,
                    "Сбросить прогресс",
                    c.onSurface,
                ) { confirmReset.value = true }
                ActionRow(Icons.Default.Delete, "Удалить колоду", c.accent) {
                    confirmDelete.value = true
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        if (pickLang.value) {
            LanguagePickerDialog(
                languages = vm.languages,
                selected = d.language,
                onSelect = { l ->
                    vm.edit { it.copy(language = l) }
                    pickLang.value = false
                },
                onDismiss = { pickLang.value = false },
            )
        }
        if (confirmReset.value) {
            ConfirmDialog(
                "Сбросить прогресс?",
                "Все карточки колоды станут новыми.",
                "Сбросить",
                onConfirm = {
                    vm.resetProgress()
                    confirmReset.value = false
                },
                onDismiss = { confirmReset.value = false },
            )
        }
        if (confirmDelete.value) {
            ConfirmDialog(
                "Удалить колоду?",
                "Колода и все её карточки будут удалены без возможности восстановления.",
                "Удалить",
                onConfirm = {
                    confirmDelete.value = false
                    vm.delete(onDeleted)
                },
                onDismiss = { confirmDelete.value = false },
            )
        }
    }
}
