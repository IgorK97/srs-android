package com.example.srs.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
fun SegmentedToggle(
    options: List<SegmentOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Srs.colors
    val shape = RoundedCornerShape(12.dp)
    Row(modifier.clip(shape).border(1.dp, c.action, shape).height(40.dp)) {
        options.forEachIndexed { i, o ->
            val sel = i == selectedIndex
            Row(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(if (sel) c.action else c.background)
                    .clickable { onSelect(i) },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Icon(o.icon, null, Modifier.size(18.dp), tint = if (sel) Color.White else c.actionText)
                Spacer(Modifier.width(6.dp))
                Text(
                    o.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (sel) Color.White else c.actionText,
                )
            }
        }
    }
}
