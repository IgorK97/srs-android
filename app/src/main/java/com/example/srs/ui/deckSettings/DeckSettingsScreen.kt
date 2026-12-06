@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.deckSettings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.srs.di.appViewModel
import com.example.srs.domain.*
import com.example.srs.domain.utils.DeckType
import com.example.srs.ui.components.*
import com.example.srs.ui.theme.Srs
import kotlinx.coroutines.launch

@Suppress("ktlint:standard:function-naming")
@Composable
fun DeckSettingsScreen(
    deckId: String,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
) {
    val vm = appViewModel { DeckSettingsViewModel(it, deckId) }
    val deck by vm.deck.collectAsStateWithLifecycle()
    val c = Srs.colors
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var pickLang by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = c.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            SrsTopBar(
                title = { Text("Настройки колоды", fontWeight = FontWeight.Bold) },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    IconButton(onClick = { vm.save(onBack) }) { Icon(Icons.Default.Check, "Сохранить") }
                },
            )
        },
    ) { padding ->
        val d = deck
        if (d == null) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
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
                onSelect = { vm.setType(if (it == 0) DeckType.REGULAR else DeckType.LANGUAGE) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(48.dp),
            )

            if (d.type == DeckType.LANGUAGE) {
                SectionHeader("Язык")
                Row(
                    Modifier.fillMaxWidth().clickable { pickLang = true }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Язык колоды", fontSize = 18.sp, modifier = Modifier.weight(1f))
                    Text(d.language?.displayName ?: "—", color = c.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = c.onSurfaceVariant)
                }
                Row(
                    Modifier.fillMaxWidth().background(c.selected).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Info, null, tint = c.actionText, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Изучаемый язык всегда на лицевой стороне карточки.", color = c.onSurfaceVariant, fontSize = 14.sp)
                }
                SwitchRow("Транскрипция (IPA)", "Создаётся автоматически, можно править", d.configuration.ipaEnabled) { v ->
                    vm.edit { deck ->
                        deck.copy(
                            configuration = deck.configuration.copy(ttsEnabled = v),
                        )
                    }
                }
                SwitchRow("Озвучка", "Системный голос: Android", d.configuration.ttsEnabled) { v ->
                    vm.edit { deck ->
                        deck.copy(configuration = deck.configuration.copy(ttsEnabled = v))
                    }
                }
                SwitchRow("Озвучивать после ответа", "Автоматически при показе ответа", d.configuration.autoSpeak) { v ->
                    vm.edit { it.copy(configuration = it.configuration.copy(autoSpeak = v)) }
                }
                ActionRow(Icons.Default.Refresh, "Создать IPA для всех карточек", c.actionText) {
                    vm.generateIpaForAll { n -> scope.launch { snack.showSnackbar("Создано транскрипций: $n") } }
                }
            }

            SectionHeader("Лимиты на день")
            StepperRow("Новых карточек", d.configuration.newPerDay, step = 5, min = 0, max = 500) { v ->
                vm.edit { it.copy(configuration = it.configuration.copy(newPerDay = v)) }
            }
            StepperRow("Повторений", d.configuration.reviewsPerDay, step = 50, min = 0, max = 9999) { v ->
                vm.edit { it.copy(configuration = it.configuration.copy(reviewsPerDay = v)) }
            }

            SectionHeader("Действия")
            ActionRow(Icons.Default.FileDownload, "Экспортировать колоду", c.onSurface) {
                scope.launch { snack.showSnackbar("Пока не реализовано") }
            }
            ActionRow(Icons.Default.Restore, "Сбросить прогресс", c.onSurface) { confirmReset = true }
            ActionRow(Icons.Default.Delete, "Удалить колоду", c.accent) { confirmDelete = true }
            Spacer(Modifier.height(24.dp))
        }
    }

    if (pickLang) {
        LanguagePickerDialog(
            languages = vm.languages,
            selected = deck?.language,
            onSelect = { l ->
                vm.edit { it.copy(language = l) }
                pickLang = false
            },
            onDismiss = { pickLang = false },
        )
    }
    if (confirmReset) {
        ConfirmDialog(
            "Сбросить прогресс?",
            "Все карточки колоды станут новыми.",
            "Сбросить",
            onConfirm = {
                vm.resetProgress()
                confirmReset = false
            },
            onDismiss = { confirmReset = false },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            "Удалить колоду?",
            "Колода и все её карточки будут удалены без возможности восстановления.",
            "Удалить",
            onConfirm = {
                confirmDelete = false
                vm.delete(onDeleted)
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun SwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    val c = Srs.colors
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 18.sp)
            Text(subtitle, fontSize = 13.sp, color = c.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun ActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = color)
        Spacer(Modifier.width(16.dp))
        Text(label, color = color, fontSize = 17.sp)
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun StepperRow(
    title: String,
    value: Int,
    step: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit,
) {
    val c = Srs.colors
    val focusManager = LocalFocusManager.current
    var textValue by remember(value) { mutableStateOf(value.toString()) }

    fun commitText() {
        val parsed = textValue.toIntOrNull()
        if (parsed != null) {
            val clamped = parsed.coerceIn(min, max)
            onChange(clamped)
            textValue = clamped.toString()
        } else {
            textValue = value.toString()
        }
    }
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 18.sp, modifier = Modifier.weight(1f))
        Row(
            Modifier.border(1.dp, c.onSurface, RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {
                focusManager.clearFocus()
                val current = textValue.toIntOrNull() ?: value
                val next =
                    if (current % step == 0) {
                        current - step
                    } else {
                        (current / step) * step
                    }
                onChange(next.coerceIn(min, max))
            }) {
                Icon(Icons.Default.Remove, "Меньше", tint = c.onSurfaceVariant)
            }
            BasicTextField(
                value = textValue,
                onValueChange = { input ->
                    val filtered =
                        input.filter {
                            it.isDigit() || (min < 0 && it == '-')
                        }
                    textValue = filtered
                    filtered.toIntOrNull()?.let { num ->
                        if (num in min..max) onChange(num)
                    }
                },
                textStyle =
                    TextStyle(
                        color = c.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                    ),
                cursorBrush = SolidColor(c.onSurface),
                singleLine = true,
                keyboardOptions =
                    KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions =
                    KeyboardActions(
                        onDone = {
                            commitText()
                            focusManager.clearFocus()
                        },
                    ),
                modifier =
                    Modifier
                        .widthIn(min = 48.dp, max = 72.dp)
                        .onFocusChanged { focusState ->
                            if (!focusState.isFocused) {
                                commitText()
                            }
                        },
            )
            IconButton(onClick = {
                focusManager.clearFocus()
                val current = textValue.toIntOrNull() ?: value
                val next = ((current / step) + 1) * step
                onChange(next.coerceIn(min, max))
            }) {
                Icon(Icons.Default.Add, "Больше", tint = c.onSurfaceVariant)
            }
        }
    }
}
