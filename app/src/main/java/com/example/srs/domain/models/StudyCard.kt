package com.example.srs.domain.models

data class StudyCard(
    val card: Card,
    val note: Note,
) {
    val id: String get() = card.id
}
