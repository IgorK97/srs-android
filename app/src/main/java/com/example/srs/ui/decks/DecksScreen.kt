@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.decks

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.srs.di.appViewModel
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckWithCounts
import com.example.srs.domain.utils.StudyMode
import com.example.srs.ui.Fmt
import com.example.srs.ui.components.*
import com.example.srs.ui.theme.Srs
import kotlinx.coroutines.launch

@Suppress("ktlint:standard:function-naming")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DecksScreen(
    onMenu: () -> Unit,
    onStudy: (deckId: String, mode: StudyMode) -> Unit,
    onAddNote: (deckId: String?) -> Unit,
    onDeckSettings: (deckId: String) -> Unit,
) {
    val vm = appViewModel { DecksViewModel(it) }
    val decks by vm.decks.collectAsStateWithLifecycle()
    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
    val c = Srs.colors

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
    val stub: () -> Unit = { scope.launch { snack.showSnackbar("Пока не реализовано") } }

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
//                    IconButton(onClick = stub) { Icon(Icons.Default.Search, "Поиск") }
//                    IconButton(onClick = stub) { Icon(Icons.Default.Sync, "Синхронизация") }
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, "Ещё") }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
//                            DropdownMenuItem(
//                                text = { Text("Импортировать") },
//                                leadingIcon = { Icon(Icons.Default.FileUpload, null) },
//                                onClick = {
//                                    menuOpen = false
//                                    stub()
//                                },
//                            )
//                            DropdownMenuItem(
//                                text = { Text("Экспортировать") },
//                                leadingIcon = { Icon(Icons.Default.FileDownload, null) },
//                                onClick = {
//                                    menuOpen = false
//                                    stub()
//                                },
//                            )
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
//                    DeckRow(
//                        item = item,
//                        selected = selected,
//                        onClick = {
//                            if (deck.isLanguage && !selected) {
//                                selectedId = deck.id
//                            } else {
//                                onStudy(deck.id, if (deck.isLanguage) deck.studyMode else StudyMode.NORMAL)
//                            }
//                        },
//                        onModeChange = { vm.setStudyMode(deck, it) },
//                    )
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

@Suppress("ktlint:standard:function-naming")
@Composable
private fun MiniFab(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Srs.colors.action,
        contentColor = Color.White,
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.size(56.dp),
    ) { Icon(icon, description) }
}

@Suppress("ktlint:standard:function-naming")
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DeckRow(
    item: DeckWithCounts,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onModeChange: (StudyMode) -> Unit,
) {
    val c = Srs.colors
    val deck = item.deck
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(if (selected) c.selected else c.background)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Box(
            Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(if (selected) c.action else Color.Transparent),
        )
        Column(Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    deck.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = c.onSurface,
                    modifier = Modifier.weight(1f, fill = false),
                )
                deck.language?.let {
                    Spacer(Modifier.width(10.dp))
                    LanguageBadge(it.tag)
                }
                Spacer(Modifier.weight(1f))
                CountsRow(item.counts)
            }
            if (selected && deck.isLanguage) {
                Spacer(Modifier.height(12.dp))
                SegmentedToggle(
                    options =
                        listOf(
                            SegmentOption("Обычный", Icons.Default.Style),
                            SegmentOption("Язык", Icons.Default.Mic),
                        ),
                    selectedIndex = if (deck.studyMode == StudyMode.PLAIN) 0 else 1,
                    onSelect = { onModeChange(if (it == 0) StudyMode.PLAIN else StudyMode.TRANSCRIPTION) },
                    modifier = Modifier.width(240.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (deck.studyMode == StudyMode.PLAIN) {
                        "Вспомнить и оценить"
                    } else {
                        "Вспомнить и произнести вслух"
                    },
                    color = c.onSurface,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text("Нажмите на колоду ещё раз, чтобы начать", color = c.onSurfaceVariant, fontSize = 12.sp)
            }
        }
    }
}
