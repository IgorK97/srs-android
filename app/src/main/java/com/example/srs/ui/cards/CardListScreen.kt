package com.example.srs.ui.cards

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.srs.di.LocalAppContainer
import com.example.srs.ui.Fmt
import com.example.srs.ui.cards.components.CardRow
import com.example.srs.ui.components.*
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun CardListScreen(
    deckId: String,
    onMenu: () -> Unit,
    onAddNote: (deckId: String) -> Unit,
    onEditNote: (noteId: String, deckId: String) -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: CardListViewModel = viewModel(factory = viewModelFactory { initializer { CardListViewModel(container, deckId) } })
    val s by vm.state.collectAsStateWithLifecycle()
    val c = LocalSrsColors.current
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
                        if (selecting) {
                            vm.toggleSelect(noteId)
                        } else {
                            onEditNote(
                                noteId,
                                item.note.deckId,
                            )
                        }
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
