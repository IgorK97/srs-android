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
import com.example.srs.ui.Fmt
import com.example.srs.ui.components.*
import com.example.srs.ui.decks.components.DeckRow
import com.example.srs.ui.decks.components.MiniFab
import com.example.srs.ui.theme.LocalSrsColors

@Composable
fun DecksScreen(
    onMenu: () -> Unit,
    onStudy: (deckId: String, mode: StudyMode) -> Unit,
    onAddNote: (deckId: String?) -> Unit,
    onDeckSettings: (deckId: String) -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: DecksViewModel = viewModel(factory = viewModelFactory { initializer { DecksViewModel(container) } })
    val decks by vm.decks.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val c = LocalSrsColors.current

    var selectedId by rememberSaveable { mutableStateOf<String?>("") }
    var fabOpen by rememberSaveable { mutableStateOf(false) }
    var showCreate by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var deckMenuId by remember { mutableStateOf<String?>(null) }
    var renameTarget by remember { mutableStateOf<Deck?>(null) }
    var deleteTarget by remember { mutableStateOf<Deck?>(null) }
    val haptics = LocalHapticFeedback.current
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val total = decks.sumOf { it.counts.total }

    Scaffold(
        containerColor = c.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            SrsTopBar(
                title = {
                    TitleWithSubtitle(
                        "SRS",
                        "На сегодня $total ${Fmt.plural(total, "карточка", "карточки", "карточек")}",
                    )
                },
                navigationIcon = { MenuButton(onMenu) },
                actions = {
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, "Ещё") }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Сменить тему") },
                                leadingIcon = { Icon(Icons.Default.LightMode, null) },
                                onClick = {
                                    menuOpen = false
                                    showTheme = true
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
                items(decks, key = { it.deck.id }) { item ->
                    val deck = item.deck
                    val selected = deck.id == selectedId
                    Box {
                        DeckRow(
                            item = item,
                            selected = selected,
                            onClick = {
                                if (deck.isLanguage && !selected) {
                                    selectedId = deck.id
                                } else {
                                    onStudy(deck.id, if (deck.isLanguage) deck.studyMode else StudyMode.PLAIN)
                                }
                            },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                deckMenuId = deck.id
                            },
                            onModeChange = { vm.setStudyMode(deck, it) },
                        )
                        DropdownMenu(
                            expanded = deckMenuId == deck.id,
                            onDismissRequest = { deckMenuId = null },
                            offset = DpOffset(16.dp, 0.dp),
                        ) {
                            DropdownMenuItem(
                                text = { Text("Переименовать") },
                                leadingIcon = { Icon(Icons.Default.Edit, null) },
                                onClick = {
                                    deckMenuId = null
                                    renameTarget = deck
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Удалить") },
                                leadingIcon = { Icon(Icons.Default.Delete, null) },
                                onClick = {
                                    deckMenuId = null
                                    deleteTarget = deck
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Настройки") },
                                leadingIcon = { Icon(Icons.Default.Settings, null) },
                                onClick = {
                                    deckMenuId = null
                                    onDeckSettings(deck.id)
                                },
                            )
                            DropdownMenuItem(
                                text = { Text("Добавить карточку") },
                                leadingIcon = { Icon(Icons.Default.PostAdd, null) },
                                onClick = {
                                    deckMenuId = null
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
                AnimatedVisibility(visible = fabOpen) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        MiniFab(Icons.Default.LibraryAdd, "Создать колоду") {
                            fabOpen = false
                            showCreate = true
                        }
                        MiniFab(Icons.Default.PostAdd, "Добавить карточку") {
                            fabOpen = false
                            onAddNote(selectedId ?: decks.firstOrNull()?.deck?.id)
                        }
                    }
                }
                FloatingActionButton(
                    onClick = { fabOpen = !fabOpen },
                    containerColor = c.accent,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.size(64.dp),
                ) { Icon(Icons.Default.Add, "Добавить", Modifier.size(32.dp)) }
            }
        }
    }

    if (showCreate) {
        CreateDeckDialog(
            languages = vm.languages,
            onCreate = { name, type, lang ->
                vm.createDeck(name, type, lang)
                showCreate = false
            },
            onDismiss = { showCreate = false },
        )
    }
    renameTarget?.let { deck ->
        RenameDeckDialog(
            currentName = deck.name,
            onConfirm = {
                vm.renameDeck(deck, it)
                renameTarget = null
            },
            onDismiss = { renameTarget = null },
        )
    }
    deleteTarget?.let { deck ->
        ConfirmDialog(
            title = "Удалить колоду ${deck.name}?",
            text = "Вместе с колодой будут удалены все ее записи, карточки и прогресс. Это действие нельзя отменить.",
            confirmLabel = "Удалить",
            onConfirm = {
                if (selectedId == deck.id) selectedId = ""
                vm.deleteDeck(deck.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
    if (showTheme) {
        ThemeDialog(themeMode, {
            vm.setTheme(it)
            showTheme = false
        }, { showTheme = false })
    }
}
