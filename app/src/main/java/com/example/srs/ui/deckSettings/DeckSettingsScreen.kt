@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.deckSettings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.srs.di.appViewModel
import com.example.srs.domain.*
import com.example.srs.ui.components.*
import com.example.srs.ui.theme.Srs
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Suppress("ktlint:standard:function-naming")
@Composable
fun DeckSettingsScreen(
    deckId: ByteArray,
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
                SwitchRow("Транскрипция (IPA)", "Создаётся автоматически, можно править", d.ipaEnabled) { v ->
                    vm.edit { it.copy(ipaEnabled = v) }
                }
                SwitchRow("Озвучка", "Системный голос: Android", d.ttsEnabled) { v ->
                    vm.edit { it.copy(ttsEnabled = v) }
                }
                SwitchRow("Озвучивать после ответа", "Автоматически при показе ответа", d.autoSpeak) { v ->
                    vm.edit { it.copy(autoSpeak = v) }
                }
                ActionRow(Icons.Default.Refresh, "Создать IPA для всех карточек", c.actionText) {
                    vm.generateIpaForAll { n -> scope.launch { snack.showSnackbar("Создано транскрипций: $n") } }
                }
            }

            SectionHeader("Лимиты на день")
            StepperRow("Новых карточек", d.newPerDay, step = 5, min = 0, max = 500) { v ->
                vm.edit { it.copy(newPerDay = v) }
            }
            StepperRow("Повторений", d.reviewsPerDay, step = 50, min = 0, max = 9999) { v ->
                vm.edit { it.copy(reviewsPerDay = v) }
            }

            SectionHeader("Алгоритм")
            Row(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Желаемое удержание", fontSize = 18.sp, modifier = Modifier.weight(1f))
                Text("${d.desiredRetention}%", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Slider(
                value = d.desiredRetention.toFloat(),
                onValueChange = { v -> vm.edit { it.copy(desiredRetention = v.roundToInt()) } },
                valueRange = 70f..97f,
                steps = 26,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("70%", fontSize = 12.sp, color = c.onSurfaceVariant)
                Text("97%", fontSize = 12.sp, color = c.onSurfaceVariant)
            }
            Text(
                "Чем выше, тем надёжнее запоминание и тем больше повторений.",
                fontSize = 13.sp,
                color = c.onSurfaceVariant,
                modifier = Modifier.padding(16.dp),
            )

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
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontSize = 18.sp, modifier = Modifier.weight(1f))
        Row(
            Modifier.border(1.dp, c.onSurface, RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onChange((value - step).coerceAtLeast(min)) }) {
                Icon(Icons.Default.Remove, "Меньше", tint = c.onSurfaceVariant)
            }
            Text("$value", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.widthIn(min = 48.dp))
            IconButton(onClick = { onChange((value + step).coerceAtMost(max)) }) {
                Icon(Icons.Default.Add, "Больше", tint = c.onSurfaceVariant)
            }
        }
    }
}
