package com.example.srs.ui.stats.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.srs.ui.theme.Srs

@Suppress("ktlint:standard:function-naming")
@Composable
fun Pie(
    values: List<Pair<Int, Color>>,
    modifier: Modifier,
) {
    val c = Srs.colors
    val total = values.sumOf { it.first }
    Canvas(modifier) {
        if (total == 0) {
            drawCircle(c.selected)
            return@Canvas
        }
        var start = -90f
        values.forEach { (v, color) ->
            if (v <= 0) return@forEach
            val sweep = 360f * v / total
            drawArc(color, start, sweep, useCenter = true)
            drawArc(c.background, start, sweep, useCenter = true, style = Stroke(3f))
            start += sweep
        }
    }
}
