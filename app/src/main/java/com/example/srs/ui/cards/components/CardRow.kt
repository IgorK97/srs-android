package com.example.srs.ui.cards.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.utils.CardState
import com.example.srs.ui.Fmt
import com.example.srs.ui.cards.CardItem
import com.example.srs.ui.theme.OrangeDot
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CardRow(
    item: CardItem,
    now: Long,
    selecting: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
) {
    val c = Srs.colors
//    val card = note.summary
//    val state = card?.state ?: CardState.NEW
    val card = item.card
    val note = item.note
    val reverse = item.cardsInNote > 1 && card.ordinal != 0
    val state = card.state
    val overdue = Fmt.isOverdue(card, now)
    val dot =
        when {
            state == CardState.NEW -> c.newCards
            overdue -> c.learning
            state == CardState.LEARNING || state == CardState.RELEARNING -> OrangeDot
            else -> c.review
        }
    val dueColor =
        when {
            state == CardState.NEW -> c.newCards
            overdue -> c.learning
            else -> c.onSurfaceVariant
        }
    Row(
        Modifier
            .fillMaxWidth()
            .background(if (selected) c.selected else c.background)
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (selecting) {
            Icon(
                if (selected) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) c.action else c.onSurfaceVariant,
            )
        } else {
            Box(Modifier.size(14.dp).clip(CircleShape).background(dot))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
//            Text(note.note.front, fontWeight = FontWeight.Bold, fontSize = 18.sp, maxLines = 1)
//            Text(note.note.back, color = c.onSurfaceVariant, fontSize = 16.sp, maxLines = 1)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (reverse) {
                    Icon(
                        Icons.Default.SwapHoriz,
                        contentDescription = "Обратная карточка",
                        tint = c.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    if (reverse) note.back else note.front,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1,
                )
            }
            Text(if (reverse) note.front else note.back, color = c.onSurfaceVariant, fontSize = 16.sp, maxLines = 1)
        }
        Spacer(Modifier.width(8.dp))
        Text(
            Fmt.dueLabel(card, now),
            color = dueColor,
            fontSize = 14.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.widthIn(max = 110.dp),
        )
    }
    HorizontalDivider(color = c.divider)
}
