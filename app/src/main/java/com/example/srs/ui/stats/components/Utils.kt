package com.example.srs.ui.stats.components

import androidx.compose.ui.graphics.Color
import java.time.LocalDate

fun niceMax(max: Int): Int {
    var top = 4
    while (top < max) top *= 2
    return top
}

class DayBar(
    val day: LocalDate,
    val parts: List<Pair<Int, Color>>,
    val description: String,
) {
    val total: Int get() = parts.sumOf { it.first }
}
