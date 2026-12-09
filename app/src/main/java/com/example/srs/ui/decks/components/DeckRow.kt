package com.example.srs.ui.decks.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.models.DeckWithCounts
import com.example.srs.domain.utils.StudyMode
import com.example.srs.ui.components.CountsRow
import com.example.srs.ui.components.LanguageBadge
import com.example.srs.ui.components.SegmentOption
import com.example.srs.ui.components.SegmentedToggle
import com.example.srs.ui.theme.LocalSrsColors

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DeckRow(
    item: DeckWithCounts,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onModeChange: (StudyMode) -> Unit,
) {
    val c = LocalSrsColors.current
    val deck = item.deck
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(if (selected) c.selected else c.background)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
    ) {
        Box(
            Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(if (selected) c.action else Color.Transparent),
        )
        Column(Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    deck.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = c.onSurface,
                    modifier = Modifier.weight(1f),
                )
                deck.language?.let {
                    Spacer(Modifier.width(10.dp))
                    LanguageBadge(it.tag)
                }
                Spacer(Modifier.widthIn(min = 5.dp))
                CountsRow(item.counts)
            }
            if (selected && deck.isLanguage) {
                Spacer(Modifier.height(12.dp))
                SegmentedToggle(
                    options =
                        listOf(
                            SegmentOption("Обычный", Icons.Default.Style),
                            SegmentOption("Язык", Icons.Default.Mic),
                        ),
                    selectedIndex = if (deck.studyMode == StudyMode.PLAIN) 0 else 1,
                    onSelect = { onModeChange(if (it == 0) StudyMode.PLAIN else StudyMode.TRANSCRIPTION) },
                    modifier = Modifier.width(240.dp),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    if (deck.studyMode == StudyMode.PLAIN) {
                        "Вспомнить и оценить"
                    } else {
                        "Вспомнить и произнести вслух"
                    },
                    color = c.onSurface,
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(4.dp))
                Text("Нажмите на колоду ещё раз, чтобы начать", color = c.onSurfaceVariant, fontSize = 12.sp)
            }
        }
    }
}
