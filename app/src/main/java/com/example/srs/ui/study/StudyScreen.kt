@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.study

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.srs.di.appViewModel
import com.example.srs.domain.models.CardDirection
import com.example.srs.domain.utils.Rating
import com.example.srs.domain.utils.StudyMode
import com.example.srs.ui.Fmt
import com.example.srs.ui.components.*
import com.example.srs.ui.theme.PurpleAction
import com.example.srs.ui.theme.Srs
import kotlinx.coroutines.launch

@Suppress("ktlint:standard:function-naming")
@Composable
fun StudyScreen(
    deckId: String,
    mode: StudyMode,
    onMenu: () -> Unit,
    onOpenDeckSettings: (String) -> Unit,
    onEditNote: (noteId: String, deckId: String) -> Unit,
    onFinished: () -> Unit,
) {
    val vm = appViewModel { StudyViewModel(it, deckId, mode) }
    val s by vm.state.collectAsStateWithLifecycle()
    val c = Srs.colors
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val isLangMode =
        s.mode == StudyMode.LANGUAGE && s.deck?.isLanguage == true &&
            s.current?.card?.direction == CardDirection.REVERSE

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshContent() }

    Scaffold(
        containerColor = c.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            SrsTopBar(
                title = {},
                navigationIcon = { MenuButton(onMenu) },
                actions = {
                    IconButton(onClick = { vm.undo() }, enabled = s.canUndo) {
                        Icon(Icons.Default.Undo, "Отменить")
                    }
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, "Ещё") }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Настройки колоды") },
                                onClick = {
                                    menuOpen = false
                                    onOpenDeckSettings(deckId)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Править запись") },
                                enabled = s.current != null,
                                onClick = {
                                    menuOpen = false
                                    // let - функция-расширение вызова лямбды и передачи самого объекта в качесте аргумента
                                    s.current?.let { onEditNote(it.note.id, deckId) }
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Удалить запись") },
                                enabled = s.current != null,
                                onClick = {
                                    menuOpen = false
                                    confirmDelete = true
                                },
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (s.current != null) {
                StudyBottomBar(
                    s = s,
                    isLangMode = isLangMode,
                    onShow = vm::showAnswer,
                    onForgot = { vm.rate(Rating.AGAIN) },
                    onRate = vm::rate,
                )
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (s.finished) {
                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("На сегодня всё!", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = onFinished,
                        colors = ButtonDefaults.buttonColors(containerColor = c.action),
                    ) { Text("К колодам") }
                }
            } else if (s.current != null) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CountsRow(s.counts, fontSize = 16)
                    s.deck?.language?.let { LanguageBadge(it.tag) }
                }
                if (isLangMode) {
                    LanguageBody(
                        s = s,
                        onMic = vm::onMic,
                        onSpeak = vm::speak,
                        onRetry = vm::retry,
                        onPlayUser = { scope.launch { snack.showSnackbar("Запись пока не сохраняется") } },
                    )
                } else {
                    NormalBody(s, onSpeak = vm::speak)
                }
            }
        }
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = "Удалить запись?",
            text = "Запись и все ее карточки будут удалены. Это действие нельзя отменить.",
            confirmLabel = "Удалить",
            onConfirm = {
                confirmDelete = false
                vm.deleteCurrentNote()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun NormalBody(
    s: StudyUiState,
    onSpeak: () -> Unit,
) {
    val sc = s.current ?: return
    val note = sc.note
    val c = Srs.colors
    val isLang = s.deck?.isLanguage == true

    val reverse = sc.card.direction == CardDirection.REVERSE
    val question = if (reverse) note.back else note.front
    val answer = if (reverse) note.front else note.back

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            question,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = c.onSurface.copy(alpha = if (s.answerShown) 0.7f else 1f),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
        )
        if (s.answerShown) {
            HorizontalDivider(color = c.onSurfaceVariant)
            Text(
                answer,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp),
            )
            // Буду показывать транскрипцию всегда только после ответа
            if (isLang && note.ipa.isNotBlank()) {
                IpaRow(note.ipa, canSpeak = s.deck?.configuration?.ttsEnabled == true, onSpeak = onSpeak)
            }
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun IpaRow(
    ipa: String,
    canSpeak: Boolean,
    onSpeak: () -> Unit,
) {
    val c = Srs.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            Modifier.border(1.dp, c.onSurfaceVariant, RoundedCornerShape(4.dp)).padding(horizontal = 6.dp, vertical = 1.dp),
        ) { Text("IPA", fontSize = 12.sp, color = c.onSurfaceVariant) }
        Text(ipa, fontSize = 24.sp)
        if (canSpeak) {
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.size(48.dp).border(1.5.dp, c.actionText, CircleShape),
            ) { Icon(Icons.Default.VolumeUp, "Озвучить", tint = c.actionText) }
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LanguageBody(
    s: StudyUiState,
    onMic: () -> Unit,
    onSpeak: () -> Unit,
    onRetry: () -> Unit,
    onPlayUser: () -> Unit,
) {
    val note = s.current?.note ?: return
    val c = Srs.colors
    val p = s.pronunciation

    if (!s.answerShown) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                note.back,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp),
            )
            Text(
                "Скажите ${s.deck?.language?.spokenPrompt ?: "вслух"}",
                color = c.onSurfaceVariant,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp),
            )
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(if (s.recording) c.accent else c.topBar)
                    .clickable(onClick = onMic),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Default.Mic, "Микрофон", Modifier.size(40.dp), tint = Color.White) }
            Spacer(Modifier.height(12.dp))
            Text(
                if (s.recording) "Слушаю…" else "Нажмите и скажите слово",
                color = c.onSurfaceVariant,
                fontSize = 15.sp,
            )
            Spacer(Modifier.height(24.dp))
        }
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            note.back,
            fontSize = 20.sp,
            color = c.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
        )
        HorizontalDivider(color = c.onSurfaceVariant)
        Text(
            note.front,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 20.dp),
        )
        if (p == null) {
            if (note.ipa.isNotBlank()) {
                IpaRow(note.ipa, canSpeak = s.deck?.configuration?.ttsEnabled == true, onSpeak = onSpeak)
            }
            return@Column
        }

        FlowRow(
            Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            p.phonemes.forEach { ph ->
                val shape = RoundedCornerShape(10.dp)
                val m =
                    if (ph.correct) {
                        Modifier.background(c.selected, shape)
                    } else {
                        Modifier.background(c.accent.copy(alpha = 0.15f), shape).border(1.dp, c.accent, shape)
                    }
                Box(
                    m.widthIn(min = 40.dp).height(52.dp).padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(ph.symbol, fontSize = 22.sp, color = if (ph.correct) c.actionText else c.accent)
                }
            }
        }

        val fbColor = if (p.hasErrors) c.accent else c.actionText
        Row(
            Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(fbColor.copy(alpha = 0.12f))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(if (p.hasErrors) Icons.Default.ErrorOutline else Icons.Default.Info, null, tint = fbColor)
            Spacer(Modifier.width(12.dp))
            Text(p.message, color = fbColor, fontSize = 15.sp)
        }

        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onSpeak,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, c.actionText),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = c.actionText),
            ) {
                Icon(Icons.Default.VolumeUp, null)
                Spacer(Modifier.width(8.dp))
                Text("Эталон")
            }
            OutlinedButton(
                onClick = onPlayUser,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, PurpleAction),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PurpleAction),
            ) {
                Icon(Icons.Default.PlayArrow, null)
                Spacer(Modifier.width(8.dp))
                Text("Вы")
            }
        }
        TextButton(
            onClick = onRetry,
            colors = ButtonDefaults.textButtonColors(contentColor = c.actionText),
        ) {
            Icon(Icons.Default.Refresh, null)
            Spacer(Modifier.width(8.dp))
            Text("Ещё раз")
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun StudyBottomBar(
    s: StudyUiState,
    isLangMode: Boolean,
    onShow: () -> Unit,
    onForgot: () -> Unit,
    onRate: (Rating) -> Unit,
) {
    val c = Srs.colors
    val hint = s.pronunciation?.suggested
    Column(Modifier.fillMaxWidth().background(c.background)) {
        if (s.answerShown && hint != null) {
            Text(
                "Подсказка: ${Fmt.ratingLabel(hint)}",
                color = c.onSurfaceVariant,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .background(c.topBar)
                .navigationBarsPadding()
                .height(64.dp),
        ) {
            if (!s.answerShown) {
                if (isLangMode) {
                    BarButton("Не помню", null, false, onForgot)
                    BarDivider()
                }
                BarButton("Показать ответ", null, false, onShow)
            } else {
                Rating.entries.forEachIndexed { i, r ->
                    if (i > 0) BarDivider()
                    BarButton(
                        label = Fmt.ratingLabel(r),
                        sub = s.intervals[r]?.let { Fmt.intervalLabel(it) },
                        highlighted = r == hint,
                        onClick = { onRate(r) },
                    )
                }
            }
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun RowScope.BarButton(
    label: String,
    sub: String?,
    highlighted: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .then(if (highlighted) Modifier.border(2.dp, Color.White) else Modifier)
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (sub != null) Text(sub, color = Color.White.copy(alpha = 0.85f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Text(label, color = Color.White, fontSize = if (sub == null) 20.sp else 17.sp, fontWeight = FontWeight.Bold)
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
private fun BarDivider() {
    Box(Modifier.width(1.dp).fillMaxHeight().background(Color.White.copy(alpha = 0.3f)))
}
