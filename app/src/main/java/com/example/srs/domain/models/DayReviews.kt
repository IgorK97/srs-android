package com.example.srs.domain.models

data class DayReviews(
    val relearn: Int,
    val young: Int,
    val mature: Int,
) {
    val total: Int get() = relearn + young + mature
}
