package com.example.srs.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.models.Lang
import com.example.srs.domain.utils.DeckType
import com.example.srs.ui.theme.Srs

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
