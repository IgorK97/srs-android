package com.example.srs.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.models.Deck
import com.example.srs.ui.theme.Srs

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
