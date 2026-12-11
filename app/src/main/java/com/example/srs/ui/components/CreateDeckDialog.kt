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
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun CreateDeckDialog(
    languages: List<Lang>,
    onCreate: (name: String, type: DeckType, language: Lang?) -> Unit,
    onDismiss: () -> Unit,
) {
    val c = LocalSrsColors.current
    val name = remember { mutableStateOf("") }
    val isLanguage = remember { mutableStateOf(false) }
    val lang = remember { mutableStateOf(languages.firstOrNull()) }
    val pickLang = remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Создать колоду") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name.value,
                    onValueChange = { newName -> name.value = newName },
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
                    selectedIndex = if (isLanguage.value) 1 else 0,
                    onSelect = { isLanguage.value = it == 1 },
                    modifier = Modifier.fillMaxWidth(),
                )
                if (isLanguage.value) {
                    PickerField("Язык", lang.value?.displayName ?: "—", { pickLang.value = true })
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
                enabled = name.value.isNotBlank(),
                onClick = {
                    onCreate(
                        name.value.trim(),
                        if (isLanguage.value) DeckType.LANGUAGE else DeckType.REGULAR,
                        if (isLanguage.value) lang.value else null,
                    )
                },
            ) { Text("Создать", color = c.accent, fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отменить", color = c.onSurface) } },
    )

    if (pickLang.value) {
        LanguagePickerDialog(languages, lang.value, {
            lang.value = it
            pickLang.value = false
        }, { pickLang.value = false })
    }
}
