package com.example.srs.ui.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.srs.ui.Fmt
import com.example.srs.ui.stats.components.DayBar
import com.example.srs.ui.stats.components.niceMax
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
fun DayBarChart(bars: List<DayBar>) {
    if (bars.isEmpty()) return
    val c = Srs.colors
    val haptics = LocalHapticFeedback.current
    val n = bars.size
    val top = niceMax(bars.maxOf { it.total })
    var selected by remember(n, bars.first().day) { mutableStateOf<Int?>(null) }

    Column {
        Box(Modifier.fillMaxWidth().heightIn(min = 44.dp)) {
            val picked = selected?.let { bars.getOrNull(it) }
            Text(
                picked?.description ?: "Удерживайте столбец, чтобы увидеть день",
                fontSize = 13.sp,
                fontWeight = if (picked != null) FontWeight.SemiBold else FontWeight.Normal,
                color = if (picked != null) c.onSurface else c.onSurfaceVariant,
            )
        }
        Row(Modifier.fillMaxWidth().height(160.dp)) {
            Column(
                Modifier.fillMaxHeight().padding(end = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.End,
            ) {
                listOf(4, 3, 2, 1, 0).forEach { Text("${top * it / 4}", fontSize = 11.sp, color = c.onSurfaceVariant) }
            }
            Canvas(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .background(c.selected)
                    .pointerInput(n) {
                        detectTapGestures(
                            onLongPress = { offset ->
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                selected = (offset.x / (size.width.toFloat() / n)).toInt().coerceIn(0, n - 1)
                            },
                            onTap = { selected = null },
                        )
                    },
            ) {
                val slot = size.width / n
                val barW = slot * 0.8f
                bars.forEachIndexed { i, bar ->
                    val x = i * slot + (slot - barW) / 2
                    if (selected == i) {
                        drawRect(
                            c.onSurface.copy(alpha = 0.15f),
                            Offset(i * slot, 0f),
                            Size(slot, size.height),
                        )
                    }
                    var y = size.height
                    bar.parts.forEach { (v, color) ->
                        val h = v.toFloat() / top * size.height
                        y -= h
                        drawRect(color, Offset(x, y), Size(barW, h))
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().padding(start = 30.dp, top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(Fmt.shortDate(bars.first().day), fontSize = 11.sp, color = c.onSurfaceVariant)
            Text(Fmt.shortDate(bars.last().day), fontSize = 11.sp, color = c.onSurfaceVariant)
        }
    }
}
