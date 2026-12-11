package com.example.srs.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.domain.models.DeckCounts
import com.example.srs.ui.utils.LocalSrsColors

@Composable
fun CountsRow(
    counts: DeckCounts,
    fontSize: Int = 20,
    modifier: Modifier = Modifier,
) {
    val c = LocalSrsColors.current
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(Pair(counts.learning, c.learning), Pair(counts.new, c.newCards), Pair(counts.review, c.review))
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
