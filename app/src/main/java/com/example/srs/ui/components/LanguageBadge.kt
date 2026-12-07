package com.example.srs.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.ui.theme.Srs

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
