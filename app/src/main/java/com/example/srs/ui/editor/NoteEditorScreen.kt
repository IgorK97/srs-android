package com.example.srs.ui.editor

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.srs.di.LocalAppContainer
import com.example.srs.domain.ipa.IpaSymbols
import com.example.srs.ui.components.*
import com.example.srs.ui.editor.components.FieldBlock
import com.example.srs.ui.editor.components.IpaField
import com.example.srs.ui.editor.components.IpaKeyboard
import com.example.srs.ui.utils.LocalSrsColors
import kotlinx.coroutines.launch

@Composable
fun NoteEditorScreen(
    noteId: String,
    deckId: String,
    onBack: () -> Unit,
) {
    val container = LocalAppContainer.current
    val vm: NoteEditorViewModel = viewModel(factory = viewModelFactory { initializer { NoteEditorViewModel(container, noteId) } })
    val s = vm.state.collectAsStateWithLifecycle()
    val c = LocalSrsColors.current
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val menuOpen = remember { mutableStateOf(false) }
    val pickDeck = remember { mutableStateOf(false) }
    val newDeck = remember { mutableStateOf(false) }
//    val deck = s.value.deck
    val focusManager = LocalFocusManager.current
//    val ipaKeyboardOpen = s.value.showIpa && s.value.ipaEditable

    BackHandler(enabled = s.value.showIpa && s.value.ipaEditable) { vm.stopIpaEdit() }

    Scaffold(
        containerColor = c.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            SrsTopBar(
                title = {
                    Text(if (s.value.isNew) "Добавить" else "Править запись", fontWeight = FontWeight.Bold)
                },
                navigationIcon = { BackButton(onBack) },
                actions = {
                    IconButton(onClick = {
                        vm.save { outcome ->
                            scope.launch {
                                when (outcome) {
                                    SaveOutcome.INVALID -> snack.showSnackbar("Заполните обе стороны карточки")
                                    SaveOutcome.ADDED -> snack.showSnackbar("Карточка добавлена")
                                    SaveOutcome.UPDATED -> onBack()
                                }
                            }
                        }
                    }) { Icon(Icons.Default.Check, "Сохранить") }
                    Box {
                        IconButton(onClick = { menuOpen.value = true }) { Icon(Icons.Default.MoreVert, "Ещё") }
                        DropdownMenu(expanded = menuOpen.value, onDismissRequest = { menuOpen.value = false }) {
                            DropdownMenuItem(
                                text = { Text("Очистить поля") },
                                onClick = {
                                    menuOpen.value = false
                                    vm.clear()
                                },
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (s.value.showIpa && s.value.ipaEditable) {
                IpaKeyboard(
                    onKey = { str -> vm.ipaInsert(str) },
                    onBackspace = { vm.ipaBackspace() },
                    onDone = { vm.stopIpaEdit() },
                )
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
            val typeLabel = if (s.value.deck?.isLanguage == true) "Двусторонняя для языков" else "Простая (с обратной стороной)"
            Row(Modifier.padding(start = 16.dp, top = 16.dp)) {
                Text("Тип карточки: ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(typeLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.onSurfaceVariant)
            }
            Row(
                Modifier.fillMaxWidth().clickable { pickDeck.value = true }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Колода: ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    buildString {
                        append(s.value.deck?.name ?: "—")
                        s.value.deck
                            ?.language
                            ?.let { append(" (${it.tag})") }
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = c.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Default.ArrowDropDown, null)
            }

            FieldBlock("Лицевая", s.value.front, { str -> vm.onFront(str) }, onFocused = { vm.stopIpaEdit() })

            if (s.value.showIpa) {
                val startIpaEdit = {
                    focusManager.clearFocus()
                    vm.startIpaEdit()
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("IPA", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(Modifier.width(4.dp))
                        IconButton(onClick = { vm.regenerateIpa() }) { Icon(Icons.Default.Repeat, "Создать заново") }
                        IconButton(onClick = { if (s.value.ipaEditable) vm.stopIpaEdit() else startIpaEdit() }) {
                            Icon(if (s.value.ipaEditable) Icons.Default.Check else Icons.Default.Edit, "Править")
                        }
                    }
                    IpaField(
                        text = IpaSymbols.strip(s.value.ipa),
                        cursor = s.value.ipaCursor,
                        editing = s.value.ipaEditable,
                        onCursorChange = { intValuePosition -> vm.ipaSetCursor(intValuePosition) },
                        onStartEdit = startIpaEdit,
                    )
                    HorizontalDivider(color = c.onSurface)
                }
            }

            FieldBlock("Оборотная", s.value.back, onChange = { str -> vm.onBack(str) }, onFocused = { vm.stopIpaEdit() })
        }
    }

    if (pickDeck.value) {
        DeckPickerDialog(
            decks = s.value.decks,
            onPick = {
                vm.selectDeck(it)
                pickDeck.value = false
            },
            onDismiss = { pickDeck.value = false },
            onNewDeck = {
                pickDeck.value = false
                newDeck.value = true
            },
        )
    }
    if (newDeck.value) {
        CreateDeckDialog(
            languages = vm.languages,
            onCreate = { name, type, lang ->
                vm.createDeck(name, type, lang)
                newDeck.value = false
            },
            onDismiss = { newDeck.value = false },
        )
    }
}
