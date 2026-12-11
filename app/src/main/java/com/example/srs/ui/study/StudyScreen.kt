package com.example.srs.ui.study

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.srs.di.LocalAppContainer
import com.example.srs.domain.utils.StudyMode
import com.example.srs.ui.components.*
import com.example.srs.ui.study.components.CardBody
import com.example.srs.ui.study.components.StudyBottomBar
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun StudyScreen(
    deckId: String,
    mode: StudyMode,
    onMenu: () -> Unit,
    onOpenDeckSettings: (String) -> Unit,
    onEditNote: (noteId: String, deckId: String) -> Unit,
    onFinished: () -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: StudyViewModel = viewModel(factory = viewModelFactory { initializer { StudyViewModel(container, deckId, mode) } })
    val s = vm.state.collectAsStateWithLifecycle()
    val c = LocalSrsColors.current
    val snack = remember { SnackbarHostState() }
    val menuOpen = remember { mutableStateOf(false) }
    val confirmDelete = remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refreshContent() }

    Scaffold(
        containerColor = c.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            SrsTopBar(
                title = {},
                navigationIcon = { MenuButton(onMenu) },
                actions = {
                    IconButton(onClick = { vm.undo() }, enabled = s.value.canUndo) {
                        Icon(Icons.Default.Undo, "Отменить")
                    }
                    Box {
                        IconButton(onClick = { menuOpen.value = true }) { Icon(Icons.Default.MoreVert, "Ещё") }
                        DropdownMenu(expanded = menuOpen.value, onDismissRequest = { menuOpen.value = false }) {
                            DropdownMenuItem(
                                text = { Text("Настройки колоды") },
                                onClick = {
                                    menuOpen.value = false
                                    onOpenDeckSettings(deckId)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Править запись") },
                                enabled = s.value.current != null,
                                onClick = {
                                    menuOpen.value = false
                                    s.value.current?.let { onEditNote(it.note.id, deckId) }
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Удалить запись") },
                                enabled = s.value.current != null,
                                onClick = {
                                    menuOpen.value = false
                                    confirmDelete.value = true
                                },
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (s.value.current != null) {
                StudyBottomBar(
                    s = s.value,
                    onShow = { vm.showAnswer() },
                    onRate = { rating -> vm.rate(rating) },
                )
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            if (s.value.finished) {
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
            } else if (s.value.current != null) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CountsRow(s.value.counts, fontSize = 16)
                    s.value.deck
                        ?.language
                        ?.let { LanguageBadge(it.tag) }
                }
                CardBody(s.value)
            }
        }
    }
    if (confirmDelete.value) {
        ConfirmDialog(
            title = "Удалить запись?",
            text = "Запись и все ее карточки будут удалены. Это действие нельзя отменить.",
            confirmLabel = "Удалить",
            onConfirm = {
                confirmDelete.value = false
                vm.deleteCurrentNote()
            },
            onDismiss = { confirmDelete.value = false },
        )
    }
}
