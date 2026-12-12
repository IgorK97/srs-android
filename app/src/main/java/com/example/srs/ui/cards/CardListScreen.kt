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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.srs.di.LocalAppContainer
import com.example.srs.domain.models.CardSortField
import com.example.srs.domain.models.NoteFilter
import com.example.srs.ui.cards.components.CardRow
import com.example.srs.ui.components.*
import com.example.srs.ui.utils.FormatMethods
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun CardListScreen(
    deckId: String,
    onMenu: () -> Unit,
    onAddNote: (deckId: String) -> Unit,
    onEditNote: (noteId: String, deckId: String) -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: CardListViewModel =
        viewModel(
            factory =
                viewModelFactory
                { initializer { CardListViewModel(container, deckId) } },
        )
    val s = vm.state.collectAsStateWithLifecycle()
    val c = LocalSrsColors.current
    val pickDeck = remember { mutableStateOf(false) }
    val moveDialog = remember { mutableStateOf(false) }
    val confirmDelete = remember { mutableStateOf(false) }
    val menuOpen = remember { mutableStateOf(false) }
    val sortMenuOpen = remember { mutableStateOf(false) }
    val queryField =
        rememberSaveable {
            mutableStateOf(
                "",
            )
        }

    val snack = remember { SnackbarHostState() }
    val selecting = s.value.selected.isNotEmpty()
    val now = remember(s.value.items) { System.currentTimeMillis() }
    val deck = s.value.deck

    Scaffold(
        containerColor = c.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            when {
                selecting -> {
                    SrsTopBar(
                        title = { Text("Выбрано: ${s.value.selected.size}", fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            IconButton(onClick = { vm.clearSelection() }) { Icon(Icons.Default.Close, "Отмена") }
                        },
                        actions = {
                            IconButton(onClick = { moveDialog.value = true }) { Icon(Icons.Default.Folder, "Переместить") }
                            if (deck?.isLanguage == true) {
                                IconButton(onClick = { vm.generateIpaForSelected() }) {
                                    Text("IPA", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                }
                            }
                            IconButton(onClick = { confirmDelete.value = true }) { Icon(Icons.Default.Delete, "Удалить") }
                        },
                    )
                }

                s.value.searching -> {
                    SrsTopBar(
                        title = {
                            TextField(
                                value = queryField.value,
                                onValueChange = { newText ->
                                    queryField.value = newText
                                    vm.setQuery(newText)
                                },
                                singleLine = true,
                                placeholder = { Text("Поиск") }, // странно, но это считается не данными, а визуальным компонентом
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
                                queryField.value = ""
                                vm.setSearching(false)
                            }
                        },
                    )
                }

                else -> {
                    SrsTopBar(
                        title = {
                            val notesWord = FormatMethods.plural(s.value.total, "заметка", "заметки", "заметок")
                            val cards = s.value.totalCards
                            val cardsWord = FormatMethods.plural(cards, "карточка", "карточки", "карточек")
                            TitleWithSubtitle(
                                title = deck?.name ?: "Нет колод",
                                subtitle = "${s.value.total} $notesWord · $cards $cardsWord",
                                badge = deck?.language?.tag,
                                dropdown = true,
                                modifier = Modifier.clickable { pickDeck.value = true },
                            )
                        },
                        navigationIcon = { MenuButton(onMenu) },
                        actions = {
                            IconButton(onClick = { deck?.let { deck -> onAddNote(deck.id) } }) {
                                Icon(Icons.Default.Add, "Добавить")
                            }
                            IconButton(onClick = { vm.setSearching(true) }) { Icon(Icons.Default.Search, "Поиск") }
                            Box {
                                IconButton(onClick = { menuOpen.value = true }) { Icon(Icons.Default.MoreVert, "Ещё") }
                                DropdownMenu(expanded = menuOpen.value, onDismissRequest = { menuOpen.value = false }) {
                                    DropdownMenuItem(
                                        text = { Text("Выбрать все") },
                                        onClick = {
                                            menuOpen.value = false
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
                        FilterChip(
                            selected = s.value.filter == f,
                            onClick = { vm.setFilter(f) },
                            label = { Text(f.label) },
                            colors =
                                FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = c.selected,
                                    selectedLabelColor = c.onSurface,
                                ),
                        )
                    }
                    Box {
                        IconButton(onClick = { sortMenuOpen.value = true }) {
                            Icon(Icons.Default.SwapVert, "Сортировка", tint = c.onSurfaceVariant)
                        }
                        DropdownMenu(expanded = sortMenuOpen.value, onDismissRequest = { sortMenuOpen.value = false }) {
                            CardSortField.entries.forEach { field ->
                                val active = s.value.sort.field == field
                                DropdownMenuItem(
                                    text = {
                                        Text(field.label, fontWeight = if (active) FontWeight.Bold else FontWeight.Normal)
                                    },
                                    trailingIcon = {
                                        if (active) {
                                            Icon(
                                                if (s.value.sort.ascending) Icons.Default.ArrowUpward else Icons.Default.ArrowDownward,
                                                contentDescription = if (s.value.sort.ascending) "По возрастанию" else "По убыванию",
                                            )
                                        }
                                    },
                                    onClick = {
                                        vm.setSort(field)
                                        sortMenuOpen.value = false
                                    },
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = c.divider)
            }
            if (s.value.items.isEmpty()) {
                item {
                    Text(
                        "Здесь пока пусто",
                        color = c.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(48.dp),
                    )
                }
            }
            items(s.value.items, key = { it.card.id }) { item ->
                val noteId = item.note.id
                CardRow(
                    item = item,
                    now = now,
                    selecting = selecting,
                    selected = noteId in s.value.selected,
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

    if (pickDeck.value) {
        DeckPickerDialog(
            decks = s.value.decks,
            onPick = {
                queryField.value = ""
                vm.setDeck(it.id)
                pickDeck.value = false
            },
            onDismiss = { pickDeck.value = false },
        )
    }
    if (moveDialog.value) {
        DeckPickerDialog(
            decks = s.value.decks.filter { it.id != deck?.id },
            onPick = {
                vm.moveSelected(it.id)
                moveDialog.value = false
            },
            onDismiss = { moveDialog.value = false },
        )
    }
    if (confirmDelete.value) {
        ConfirmDialog(
            title = "Удалить записи?",
            text = "Будет удалено: ${s.value.selected.size}. Это действие нельзя отменить.",
            confirmLabel = "Удалить",
            onConfirm = {
                vm.deleteSelected()
                confirmDelete.value = false
            },
            onDismiss = { confirmDelete.value = false },
        )
    }
}
