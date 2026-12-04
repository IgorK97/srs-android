package com.example.srs.domain.models

data class DeckCounts(
    val learning: Int,
    val new: Int,
    val review: Int,
) {
    val total: Int get() = learning + new + review
}
