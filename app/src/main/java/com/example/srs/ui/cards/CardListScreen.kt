@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.cards

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.srs.di.appViewModel
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.NoteWithCards
import com.example.srs.domain.utils.CardState
import com.example.srs.domain.utils.NoteState
import com.example.srs.ui.Fmt
import com.example.srs.ui.components.*
import com.example.srs.ui.theme.OrangeDot
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CardListScreen(
    deckId: String,
    onMenu: () -> Unit,
    onAddNote: (deckId: String) -> Unit,
    onEditNote: (noteId: String, deckId: String) -> Unit,
) {
    val vm = appViewModel { CardListViewModel(it, deckId) }
    val s by vm.state.collectAsStateWithLifecycle()
    val c = Srs.colors
    var pickDeck by remember { mutableStateOf(false) }
    var moveDialog by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }

    var sortMenuOpen by remember { mutableStateOf(false) }
    var queryField by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(
            TextFieldValue(""),
        )
    }

    val snack = remember { SnackbarHostState() }
    val selecting = s.selected.isNotEmpty()
    val now = remember(s.items) { System.currentTimeMillis() }
    val deck = s.deck

    Scaffold(
        containerColor = c.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            when {
                selecting -> {
                    SrsTopBar(
                        title = { Text("Выбрано: ${s.selected.size}", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { vm.clearSelection() }) { Icon(Icons.Default.Close, "Отмена") }
                        },
                        actions = {
                            IconButton(onClick = { moveDialog = true }) { Icon(Icons.Default.Folder, "Переместить") }
//                            IconButton(onClick = { vm.rescheduleSelected() }) {
//                                Icon(Icons.Default.Schedule, "Повторить сегодня")
//                            }
                            if (deck?.isLanguage == true) {
                                IconButton(onClick = { vm.generateIpaForSelected() }) {
                                    Text("IPA", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                            IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, "Удалить") }
                        },
                    )
                }

                s.searching -> {
                    SrsTopBar(
                        title = {
                            TextField(
                                value = queryField,
                                onValueChange = {
                                    queryField = it
                                    vm.setQuery(it.text)
                                },
                                singleLine = true,
                                placeholder = { Text("Поиск") },
                                colors =
                                    TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        cursorColor = Color.White,
                                        focusedPlaceholderColor = Color.White.copy(alpha = 0.7f),
                                        unfocusedPlaceholderColor = Color.White.copy(alpha = 0.7f),
                                    ),
                            )
                        },
                        navigationIcon = {
                            BackButton {
                                queryField = TextFieldValue("")
                                vm.setSearching(false)
                            }
                        },
                    )
                }

                else -> {
                    SrsTopBar(
                        title = {
                            val notesWord = Fmt.plural(s.total, "заметка", "заметки", "заметок")
//                            val cards = if (deck?.isLanguage == true) s.total * 2 else s.total
                            val cards = s.totalCards
                            val cardsWord = Fmt.plural(cards, "карточка", "карточки", "карточек")
                            TitleWithSubtitle(
                                title = deck?.name ?: "Нет колод",
                                subtitle = "${s.total} $notesWord · $cards $cardsWord",
                                badge = deck?.language?.tag,
                                dropdown = true,
                                modifier = Modifier.clickable { pickDeck = true },
                            )
                        },
                        navigationIcon = { MenuButton(onMenu) },
                        actions = {
                            IconButton(onClick = { deck?.let { onAddNote(it.id) } }) {
                                Icon(Icons.Default.Add, "Добавить")
                            }
                            IconButton(onClick = { vm.setSearching(true) }) { Icon(Icons.Default.Search, "Поиск") }
                            Box {
                                IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, "Ещё") }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Выбрать все") },
                                        onClick = {
                                            menuOpen = false
//                                            s.notes.forEach { if (it.id !in s.selected) vm.toggleSelect(it.id) }
                                            vm.selectAllVisible()
                                        },
                                    )
                                }
                            }
                        },
                    )
                }
            }
        },
    ) { padding ->
        LazyColumn(Modifier.padding(padding).fillMaxSize()) {
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    NoteFilter.entries.forEach { f ->
                        if (f == NoteFilter.NO_IPA && deck?.isLanguage != true) return@forEach
                        FilterChip(
                            selected = s.filter == f,
                            onClick = { vm.setFilter(f) },
                            label = { Text(f.label) },
                            colors =
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = c.selected,
                                    selectedLabelColor = c.onSurface,
                                ),
                        )
                    }
//                    IconButton(onClick = { vm.toggleSort() }) {
//                        Icon(Icons.Default.SwapVert, "Сортировка", tint = c.onSurfaceVariant)
//                    }
                    Box {
                        IconButton(onClick = { sortMenuOpen = true }) {
                            Icon(Icons.Default.SwapVert, "Сортировка", tint = c.onSurfaceVariant)
                        }
                        DropdownMenu(expanded = sortMenuOpen, onDismissRequest = { sortMenuOpen = false }) {
                            CardSortField.entries.forEach { field ->
                                val active = s.sort.field == field
                                DropdownMenuItem(
                                    text = {
                                        Text(field.label, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                                    },
                                    trailingIcon = {
                                        if (active) {
                                            Icon(
                                                if (s.sort.ascending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                                contentDescription = if (s.sort.ascending) "По возрастанию" else "По убыванию",
                                            )
                                        }
                                    },
                                    onClick = {
                                        // повторный выбор того же поля меняет направление
                                        vm.setSort(field)
                                        sortMenuOpen = false
                                    },
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = c.divider)
            }
            if (s.items.isEmpty()) {
                item {
                    Text(
                        "Здесь пока пусто",
                        color = c.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(48.dp),
                    )
                }
            }
            items(s.items, key = { it.card.id }) { item ->
                val noteId = item.note.id
                CardRow(
                    item = item,
                    now = now,
                    selecting = selecting,
                    selected = noteId in s.selected,
                    onClick = {
                        if (selecting) vm.toggleSelect(noteId) else onEditNote(noteId, item.note.deckId)
                    },
                    onLongClick = { vm.toggleSelect(noteId) },
                )
            }
        }
    }

    if (pickDeck) {
        DeckPickerDialog(
            decks = s.decks,
            onPick = {
                queryField = TextFieldValue("")
                vm.setDeck(it.id)
                pickDeck = false
            },
            onDismiss = { pickDeck = false },
        )
    }
    if (moveDialog) {
        DeckPickerDialog(
            decks = s.decks.filter { it.id != deck?.id },
            onPick = {
                vm.moveSelected(it.id)
                moveDialog = false
            },
            onDismiss = { moveDialog = false },
        )
    }
    if (confirmDelete) {
        ConfirmDialog(
            title = "Удалить записи?",
            text = "Будет удалено: ${s.selected.size}. Это действие нельзя отменить.",
            confirmLabel = "Удалить",
            onConfirm = {
                vm.deleteSelected()
                confirmDelete = false
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Suppress("ktlint:standard:function-naming")
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CardRow(
    item: CardItem,
    now: Long,
    selecting: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val c = Srs.colors
//    val card = note.summary
//    val state = card?.state ?: CardState.NEW
    val card = item.card
    val note = item.note
    val reverse = item.cardsInNote > 1 && card.ordinal != 0
    val state = card.state
    val overdue = Fmt.isOverdue(card, now)
    val dot =
        when {
            state == CardState.NEW -> c.newCards
            overdue -> c.learning
            state == CardState.LEARNING || state == CardState.RELEARNING -> OrangeDot
            else -> c.review
        }
    val dueColor =
        when {
            state == CardState.NEW -> c.newCards
            overdue -> c.learning
            else -> c.onSurfaceVariant
        }
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (selected) c.selected else c.background)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selecting) {
            Icon(
                if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) c.action else c.onSurfaceVariant,
            )
        } else {
            Box(Modifier.size(14.dp).clip(CircleShape).background(dot))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
//            Text(note.note.front, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1)
//            Text(note.note.back, color = c.onSurfaceVariant, fontSize = 16.sp, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (reverse) {
                    Icon(
                        Icons.Default.SwapHoriz,
                        contentDescription = "Обратная карточка",
                        tint = c.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    if (reverse) note.back else note.front,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1,
                )
            }
            Text(if (reverse) note.front else note.back, color = c.onSurfaceVariant, fontSize = 16.sp, maxLines = 1)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            Fmt.dueLabel(card, now),
            color = dueColor,
            fontSize = 14.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(max = 110.dp),
        )
    }
    HorizontalDivider(color = c.divider)
}
