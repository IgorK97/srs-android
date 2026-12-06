@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.*
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckCounts
import com.example.srs.domain.models.Lang
import com.example.srs.domain.utils.DeckType
import com.example.srs.domain.utils.ThemeMode
import com.example.srs.ui.theme.Srs

data class SegmentOption(
    val label: String,
    val icon: ImageVector,
)

@Suppress("ktlint:standard:function-naming")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SrsTopBar(
    title: @Composable () -> Unit,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {},
) {
    val c = Srs.colors
    TopAppBar(
        title = title,
        navigationIcon = navigationIcon,
        actions = actions,
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = c.topBar,
                titleContentColor = c.onTopBar,
                navigationIconContentColor = c.onTopBar,
                actionIconContentColor = c.onTopBar,
            ),
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun MenuButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) { Icon(Icons.Default.Menu, contentDescription = "Меню") }
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun BackButton(onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun TitleWithSubtitle(
    title: String,
    subtitle: String? = null,
    badge: String? = null,
    dropdown: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                title,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (badge != null) {
                Spacer(Modifier.width(6.dp))
                Text(badge, fontSize = 13.sp)
            }
            if (dropdown) Icon(Icons.Default.ArrowDropDown, contentDescription = null)
        }
        if (subtitle != null) {
            Text(subtitle, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun CountsRow(
    counts: DeckCounts,
    fontSize: Int = 20,
    modifier: Modifier = Modifier,
) {
    val c = Srs.colors
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(counts.learning to c.learning, counts.new to c.newCards, counts.review to c.review)
            .forEach { (n, color) ->
                Text(
                    "$n",
                    color = color,
                    fontWeight = FontWeight.Bold,
                    fontSize = fontSize.sp,
                    textAlign = TextAlign.End,
                    modifier = Modifier.widthIn(min = (fontSize * 1.9f).dp),
                )
            }
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun LanguageBadge(
    tag: String,
    modifier: Modifier = Modifier,
) {
    val c = Srs.colors
    Box(
        modifier
            .border(1.dp, c.action, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 2.dp),
    ) {
        Text(tag, color = c.actionText, fontWeight = FontWeight.Bold, fontSize = 13.sp)
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun SegmentedToggle(
    options: List<SegmentOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Srs.colors
    val shape = RoundedCornerShape(12.dp)
    Row(modifier.clip(shape).border(1.dp, c.action, shape).height(40.dp)) {
        options.forEachIndexed { i, o ->
            val sel = i == selectedIndex
            Row(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (sel) c.action else c.background)
                    .clickable { onSelect(i) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(o.icon, null, Modifier.size(18.dp), tint = if (sel) Color.White else c.actionText)
                Spacer(Modifier.width(6.dp))
                Text(
                    o.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (sel) Color.White else c.actionText,
                )
            }
        }
    }
}

/** Поле-«выпадашка»: подпись + значение, по клику — любое действие. */
@Suppress("ktlint:standard:function-naming")
@Composable
fun PickerField(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Srs.colors
    Row(
        modifier
            .fillMaxWidth()
            .border(1.dp, c.onSurfaceVariant, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 12.sp, color = c.onSurfaceVariant)
            Text(value, fontSize = 16.sp)
        }
        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun LanguagePickerDialog(
    languages: List<Lang>,
    selected: Lang?,
    onSelect: (Lang) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = Srs.colors
    var query by remember { mutableStateOf("") }
    val filtered =
        remember(query, languages) {
            languages.filter { it.displayName.contains(query, true) || it.tag.contains(query, true) }
        }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Язык колоды") },
        text = {
            Column {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Поиск языка") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(Modifier.height(8.dp))
                LazyColumn(Modifier.heightIn(max = 240.dp)) {
                    items(filtered, key = { it.tag }) { lang ->
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (lang.tag == selected?.tag) c.selected else Color.Transparent)
                                .clickable { onSelect(lang) }
                                .padding(12.dp),
                        ) {
                            Text(lang.displayName, fontWeight = FontWeight.Medium)
                            Text(lang.tag, fontSize = 13.sp, color = c.onSurfaceVariant)
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Показаны языки, для которых на устройстве есть возможность озвучивания.",
                    fontSize = 13.sp,
                    color = c.onSurfaceVariant,
                )
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отменить", color = c.onSurface) } },
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun CreateDeckDialog(
    languages: List<Lang>,
    onCreate: (name: String, type: DeckType, language: Lang?) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = Srs.colors
    var name by rememberSaveable { mutableStateOf("") }
    var isLanguage by rememberSaveable { mutableStateOf(false) }
    var lang by remember { mutableStateOf(languages.firstOrNull()) }
    var pickLang by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Создать колоду") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    singleLine = true,
                    label = { Text("Имя") },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Тип колоды", fontSize = 14.sp)
                SegmentedToggle(
                    options =
                        listOf(
                            SegmentOption("Обычная", Icons.Default.Style),
                            SegmentOption("Языковая", Icons.Default.Language),
                        ),
                    selectedIndex = if (isLanguage) 1 else 0,
                    onSelect = { isLanguage = it == 1 },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (isLanguage) {
                    PickerField("Язык", lang?.displayName ?: "—", { pickLang = true })
                    Text(
                        "Этот язык — на лицевой стороне карточек. Транскрипция и озвучивание создаются " +
                            "автоматически. Изменить можно позднее в настройках колоды.",
                        fontSize = 14.sp,
                        color = c.onSurfaceVariant,
                    )
                } else {
                    Text(
                        "Для любых тем: термины, формулы, определения.",
                        fontSize = 14.sp,
                        color = c.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = {
                    onCreate(
                        name.trim(),
                        if (isLanguage) DeckType.LANGUAGE else DeckType.REGULAR,
                        if (isLanguage) lang else null,
                    )
                },
            ) { Text("Создать", color = c.accent, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отменить", color = c.onSurface) } },
    )

    if (pickLang) {
        LanguagePickerDialog(languages, lang, {
            lang = it
            pickLang = false
        }, { pickLang = false })
    }
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun RenameDeckDialog(
    currentName: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = Srs.colors
    var name by rememberSaveable { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Переименовать колоду") },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                label = { Text("Имя") },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank(),
                onClick = { onConfirm(name.trim()) },
            ) {
                Text("Сохранить", color = c.accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отменить", color = c.onSurface) } },
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun DeckPickerDialog(
    decks: List<Deck>,
    onPick: (Deck) -> Unit,
    onDismiss: () -> Unit,
    onNewDeck: (() -> Unit)? = null,
) {
    val c = Srs.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Выбрать колоду") },
        text = {
            LazyColumn {
                items(decks, key = { it.id }) { deck ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onPick(deck) }.padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(deck.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        deck.language?.let {
                            Spacer(Modifier.width(8.dp))
                            LanguageBadge(it.tag)
                        }
                    }
                    HorizontalDivider(color = c.divider)
                }
            }
        },
        confirmButton = {
            if (onNewDeck != null) {
                TextButton(onClick = onNewDeck) {
                    Text("Новая колода", color = c.accent, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отменить", color = c.onSurface) } },
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun ThemeDialog(
    current: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = Srs.colors
    val items =
        listOf(
            ThemeMode.SYSTEM to "Как в системе",
            ThemeMode.LIGHT to "Светлая",
            ThemeMode.DARK to "Тёмная",
        )
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Тема") },
        text = {
            Column {
                items.forEach { (mode, label) ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onSelect(mode) }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(
                            selected = mode == current,
                            onClick = { onSelect(mode) },
                            colors = RadioButtonDefaults.colors(selectedColor = c.accent),
                        )
                        Text(label, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Закрыть", color = c.onSurface) } },
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    val c = Srs.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmLabel, color = c.accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отменить", color = c.onSurface) } },
    )
}

@Suppress("ktlint:standard:function-naming")
@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        color = Srs.colors.actionText,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}
