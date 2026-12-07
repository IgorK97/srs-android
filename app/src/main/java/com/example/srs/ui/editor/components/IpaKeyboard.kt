package com.example.srs.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.ipa.IpaGroup
import com.example.srs.domain.ipa.IpaSymbols
import com.example.srs.ui.theme.Srs

/**
 * Экранная клавиатура со всеми IPA-символами английского. Заменяет системную клавиатуру
 * на время правки транскрипции, поэтому ввести что-то, кроме IPA, в поле нельзя.
 *
 * Состояние не хранит: вставка/удаление/курсор — в ViewModel (см. NoteEditorViewModel.ipaInsert и др.).
 */
@Suppress("ktlint:standard:function-naming")
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IpaKeyboard(
    onKey: (String) -> Unit,
    onBackspace: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Srs.colors
    var group by remember { mutableStateOf(IpaGroup.VOWELS) }

    Column(modifier.fillMaxWidth().background(c.background).navigationBarsPadding()) {
        HorizontalDivider(color = c.divider)
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IpaGroup.entries.forEach { g ->
                FilterChip(
                    selected = g == group,
                    onClick = { group = g },
                    label = { Text(g.title) },
                    colors =
                        FilterChipDefaults.filterChipColors(
                            selectedContainerColor = c.selected,
                            selectedLabelColor = c.onSurface,
                        ),
                )
            }
        }
        FlowRow(
            Modifier
                .fillMaxWidth()
                .height(176.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IpaSymbols.keys(group).forEach { key -> IpaKeyButton(key, onKey) }
        }
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ControlKey(Modifier.weight(1f), onClick = onBackspace) {
                Icon(Icons.AutoMirrored.Filled.Backspace, "Стереть", tint = c.onSurface)
            }
            ControlKey(Modifier.weight(2f), onClick = { onKey(" ") }) {
                Text("Пробел", color = c.onSurfaceVariant, fontSize = 15.sp)
            }
            ControlKey(Modifier.weight(1.5f), onClick = onDone, container = c.action) {
                Text("Готово", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}
