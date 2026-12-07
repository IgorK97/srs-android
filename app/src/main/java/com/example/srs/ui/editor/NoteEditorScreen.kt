@file:Suppress("ktlint:standard:no-wildcard-imports")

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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.srs.di.appViewModel
import com.example.srs.domain.ipa.IpaSymbols
import com.example.srs.ui.components.*
import com.example.srs.ui.theme.Srs
import kotlinx.coroutines.launch

@Suppress("ktlint:standard:function-naming")
@Composable
fun NoteEditorScreen(
    noteId: String,
    deckId: String,
    onBack: () -> Unit,
) {
    val vm = appViewModel { NoteEditorViewModel(it, noteId, deckId) }
    val s by vm.state.collectAsStateWithLifecycle()
    val c = Srs.colors
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var menuOpen by remember { mutableStateOf(false) }
    var pickDeck by remember { mutableStateOf(false) }
    var newDeck by remember { mutableStateOf(false) }
    var preview by remember { mutableStateOf(false) }
    val deck = s.deck
    val focusManager = LocalFocusManager.current
    val ipaKeyboardOpen = s.showIpa && s.ipaEditable

    BackHandler(enabled = ipaKeyboardOpen) { vm.stopIpaEdit() }

    Scaffold(
        containerColor = c.background,
        snackbarHost = { SnackbarHost(snack) },
        topBar = {
            SrsTopBar(
                title = {
                    Text(if (s.isNew) "Добавить" else "Править запись", fontWeight = FontWeight.Bold)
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
                    IconButton(onClick = { preview = true }) { Icon(Icons.Default.Visibility, "Предпросмотр") }
                    Box {
                        IconButton(onClick = { menuOpen = true }) { Icon(Icons.Default.MoreVert, "Ещё") }
                        DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                            DropdownMenuItem(
                                text = { Text("Очистить поля") },
                                onClick = {
                                    menuOpen = false
                                    vm.clear()
                                },
                            )
                        }
                    }
                },
            )
        },
        bottomBar = {
            if (ipaKeyboardOpen) {
                IpaKeyboard(onKey = vm::ipaInsert, onBackspace = vm::ipaBackspace, onDone = vm::stopIpaEdit)
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
            val typeLabel = if (deck?.isLanguage == true) "Двусторонняя для языков" else "Простая (с обратной стороной)"
            Row(Modifier.padding(start = 16.dp, top = 16.dp)) {
                Text("Тип карточки: ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(typeLabel, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.onSurfaceVariant)
            }
            Row(
                Modifier.fillMaxWidth().clickable { pickDeck = true }.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Колода: ", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(
                    buildString {
                        append(deck?.name ?: "—")
                        deck?.language?.let { append(" (${it.tag})") }
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = c.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Icon(Icons.Default.ArrowDropDown, null)
            }

            FieldBlock("Лицевая", s.front, vm::onFront, onFocused = vm::stopIpaEdit)

            if (s.showIpa) {
                val startIpaEdit = {
                    focusManager.clearFocus()
                    vm.startIpaEdit()
                }
                Column(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                    Row(Modifier.padding(start = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("IPA", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        Spacer(Modifier.width(4.dp))
                        IconButton(onClick = vm::speak) { Icon(Icons.Default.VolumeUp, "Озвучить") }
                        IconButton(onClick = vm::regenerateIpa) { Icon(Icons.Default.Repeat, "Создать заново") }
                        IconButton(onClick = { if (s.ipaEditable) vm.stopIpaEdit() else startIpaEdit() }) {
                            Icon(if (s.ipaEditable) Icons.Default.Check else Icons.Default.Edit, "Править")
                        }
                    }
                    IpaField(
                        text = IpaSymbols.strip(s.ipa),
                        cursor = s.ipaCursor,
                        editing = s.ipaEditable,
                        onCursorChange = vm::ipaSetCursor,
                        onStartEdit = startIpaEdit,
                    )
                    HorizontalDivider(color = c.onSurface)
                }
//                FieldBlock(
//                    label = "IPA",
//                    value = s.ipa,
//                    onChange = vm::onIpa,
//                    readOnly = !s.ipaEditable,
//                    grayWhenEmpty = true,
//                    trailing = {
//                        IconButton(onClick = vm::speak) { Icon(Icons.Default.VolumeUp, "Озвучить") }
//                        IconButton(onClick = vm::regenerateIpa) { Icon(Icons.Default.Repeat, "Создать заново") }
//                        IconButton(onClick = vm::toggleIpaEdit) { Icon(Icons.Default.Edit, "Править") }
//                    },
//                )
            }

            FieldBlock("Оборотная", s.back, vm::onBack, onFocused = vm::stopIpaEdit)
        }
    }

    if (pickDeck) {
        DeckPickerDialog(
            decks = s.decks,
            onPick = {
                vm.selectDeck(it)
                pickDeck = false
            },
            onDismiss = { pickDeck = false },
            onNewDeck = {
                pickDeck = false
                newDeck = true
            },
        )
    }
    if (newDeck) {
        CreateDeckDialog(
            languages = vm.languages,
            onCreate = { name, type, lang ->
                vm.createDeck(name, type, lang)
                newDeck = false
            },
            onDismiss = { newDeck = false },
        )
    }
    if (preview) {
        val isLang = deck?.isLanguage == true
        AlertDialog(
            onDismissRequest = { preview = false },
            title = { Text("Предпросмотр") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (isLang) s.back else s.front, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    HorizontalDivider()
                    Text(if (isLang) s.front else s.back, fontSize = 20.sp)
                    if (isLang && s.ipa.isNotBlank()) Text(s.ipa, color = c.onSurfaceVariant)
                }
            },
            confirmButton = { TextButton(onClick = { preview = false }) { Text("Закрыть", color = c.onSurface) } },
        )
    }
}
