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
//    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
//    val isLangMode =
//        s.mode == StudyMode.LANGUAGE && s.deck?.isLanguage == true &&
//            s.current?.card?.direction == CardDirection.REVERSE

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
//                    isLangMode = isLangMode,
                    onShow = vm::showAnswer,
//                    onForgot = { vm.rate(Rating.AGAIN) },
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
                CardBody(s, onSpeak = vm::speak)
//                if (isLangMode) {
//                    LanguageBody(
//                        s = s,
//                        onMic = vm::onMic,
//                        onSpeak = vm::speak,
//                        onRetry = vm::retry,
//                        onPlayUser = { scope.launch { snack.showSnackbar("Запись пока не сохраняется") } },
//                    )
//                } else {
//                    NormalBody(s, onSpeak = vm::speak)
//                }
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
