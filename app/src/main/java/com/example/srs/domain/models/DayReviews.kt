package com.example.srs.domain.models

import java.time.LocalDate

data class DayReviews(
    val day: LocalDate,
    val learn: Int,
    val relearn: Int,
    val review: Int,
) {
    val total: Int get() = learn + relearn + review
}
