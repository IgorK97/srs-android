package com.example.srs.domain.models

data class NoteWithCards(
    val note: Note,
    val cards: List<Card>,
) {
    val id: String get() = note.id
}
