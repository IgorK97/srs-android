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
import com.example.srs.ui.theme.Srs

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
