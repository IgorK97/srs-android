package com.example.srs.ui.decks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.srs.di.LocalAppContainer
import com.example.srs.domain.models.Deck
import com.example.srs.domain.utils.StudyMode
import com.example.srs.ui.components.*
import com.example.srs.ui.decks.components.DeckRow
import com.example.srs.ui.decks.components.MiniFab
import com.example.srs.ui.utils.FormatMethods
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun DecksScreen(
    onMenu: () -> Unit,
    onStudy: (deckId: String, mode: StudyMode) -> Unit,
    onAddNote: (deckId: String?) -> Unit,
    onDeckSettings: (deckId: String) -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: DecksViewModel = viewModel(factory = viewModelFactory { initializer { DecksViewModel(container) } })
    val decks = vm.decks.collectAsStateWithLifecycle(initialValue = emptyList())
    val themeMode = vm.themeMode.collectAsStateWithLifecycle()
    val c = LocalSrsColors.current

    val selectedId = rememberSaveable { mutableStateOf<String?>("") }
    val fabOpen = rememberSaveable { mutableStateOf(false) }
    val showCreate = remember { mutableStateOf(false) }
    val showTheme = remember { mutableStateOf(false) }
    val menuOpen = remember { mutableStateOf(false) }
    val deckMenuId = remember { mutableStateOf<String?>(null) }
    val renameTarget = remember { mutableStateOf<Deck?>(null) }
    val deleteTarget = remember { mutableStateOf<Deck?>(null) }
    val haptics = LocalHapticFeedback.current
    val snack = remember { SnackbarHostState() }

    val total = decks.value.sumOf { deck -> deck.counts.total }

    Scaffold(
        containerColor = c.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            SrsTopBar(
                title = {
                    TitleWithSubtitle(
                        "SRS",
                        "На сегодня $total ${FormatMethods.plural(total, "карточка", "карточки", "карточек")}",
                    )
                },
                navigationIcon = { MenuButton(onMenu) },
                actions = {
                    Box {
                        IconButton(onClick = { menuOpen.value = true }) { Icon(Icons.Default.MoreVert, "Ещё") }
                        DropdownMenu(expanded = menuOpen.value, onDismissRequest = { menuOpen.value = false }) {
                            DropdownMenuItem(
                                text = { Text("Сменить тему") },
                                leadingIcon = { Icon(Icons.Default.LightMode, null) },
                                onClick = {
                                    menuOpen.value = false
                                    showTheme.value = true
                                },
                            )
                        }
                    }
                },
            )
        },
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 120.dp)) {
                items(decks.value, key = { it.deck.id }) { item ->
                    val deck = item.deck
                    val selected = deck.id == selectedId.value
                    Box {
                        DeckRow(
                            item = item,
                            selected = selected,
                            onClick = {
                                if (deck.isLanguage && !selected) {
                                    selectedId.value = deck.id
                                } else {
                                    onStudy(deck.id, if (deck.isLanguage) deck.studyMode else StudyMode.PLAIN)
                                }
                            },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                deckMenuId.value = deck.id
                            },
                            onModeChange = { vm.setStudyMode(deck, it) },
                        )
                        DropdownMenu(
                            expanded = deckMenuId.value == deck.id,
                            onDismissRequest = { deckMenuId.value = null },
                            offset = DpOffset(16.dp, 0.dp),
                        ) {
                            DropdownMenuItem(
                                text = { Text("Переименовать") },
                                leadingIcon = { Icon(Icons.Default.Edit, null) },
                                onClick = {
                                    deckMenuId.value = null
                                    renameTarget.value = deck
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Удалить") },
                                leadingIcon = { Icon(Icons.Default.Delete, null) },
                                onClick = {
                                    deckMenuId.value = null
                                    deleteTarget.value = deck
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Настройки") },
                                leadingIcon = { Icon(Icons.Default.Settings, null) },
                                onClick = {
                                    deckMenuId.value = null
                                    onDeckSettings(deck.id)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Добавить карточку") },
                                leadingIcon = { Icon(Icons.Default.PostAdd, null) },
                                onClick = {
                                    deckMenuId.value = null
                                    onAddNote(deck.id)
                                },
                            )
                        }
                    }
                }
            }

            Column(
                Modifier.align(Alignment.BottomEnd).padding(16.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AnimatedVisibility(visible = fabOpen.value) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MiniFab(Icons.Default.LibraryAdd, "Создать колоду") {
                            fabOpen.value = false
                            showCreate.value = true
                        }
                        MiniFab(Icons.Default.PostAdd, "Добавить карточку") {
                            fabOpen.value = false
                            onAddNote(
                                selectedId.value ?: decks.value
                                    .firstOrNull()
                                    ?.deck
                                    ?.id,
                            )
                        }
                    }
                }
                FloatingActionButton(
                    onClick = { fabOpen.value = !fabOpen.value },
                    containerColor = c.accent,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.size(64.dp),
                ) { Icon(Icons.Default.Add, "Добавить", Modifier.size(32.dp)) }
            }
        }
    }

    if (showCreate.value) {
        CreateDeckDialog(
            languages = vm.languages,
            onCreate = { name, type, lang ->
                vm.createDeck(name, type, lang)
                showCreate.value = false
            },
            onDismiss = { showCreate.value = false },
        )
    }
    renameTarget.value?.let { deck ->
        RenameDeckDialog(
            currentName = deck.name,
            onConfirm = {
                vm.renameDeck(deck, it)
                renameTarget.value = null
            },
            onDismiss = { renameTarget.value = null },
        )
    }
    deleteTarget.value?.let { deck ->
        ConfirmDialog(
            title = "Удалить колоду ${deck.name}?",
            text = "Вместе с колодой будут удалены все ее записи, карточки и прогресс. Это действие нельзя отменить.",
            confirmLabel = "Удалить",
            onConfirm = {
                if (selectedId.value == deck.id) selectedId.value = ""
                vm.deleteDeck(deck.id)
                deleteTarget.value = null
            },
            onDismiss = { deleteTarget.value = null },
        )
    }
    if (showTheme.value) {
        ThemeDialog(themeMode.value, {
            vm.setTheme(it)
            showTheme.value = false
        }, { showTheme.value = false })
    }
}
