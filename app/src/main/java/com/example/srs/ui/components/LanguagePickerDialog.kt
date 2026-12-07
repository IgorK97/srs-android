package com.example.srs.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.models.Lang
import com.example.srs.ui.theme.Srs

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
//                OutlinedTextField(
//                    value = query,
//                    onValueChange = { query = it },
//                    singleLine = true,
//                    placeholder = { Text("Поиск языка") },
//                    leadingIcon = { Icon(Icons.Default.Search, null) },
//                    shape = RoundedCornerShape(50),
//                    modifier = Modifier.fillMaxWidth(),
//                )
//                Spacer(Modifier.height(8.dp))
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
                    "Вариант английского влияет на транскрипцию и голос озвучивания",
                    fontSize = 13.sp,
                    color = c.onSurfaceVariant,
                )
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Отменить", color = c.onSurface) } },
    )
}
