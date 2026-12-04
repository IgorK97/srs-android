package com.example.srs.domain.models

data class DeckStats(
    val newCount: Int,
    val young: Int,
    val mature: Int,
    val relearning: Int,
    val reviews: List<DayReviews>,
    val added: List<Int>,
) {
    val totalCards: Int get() = newCount + young + mature + relearning
}
