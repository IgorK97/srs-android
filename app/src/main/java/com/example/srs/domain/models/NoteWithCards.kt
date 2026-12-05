package com.example.srs.domain.models

import com.example.srs.domain.utils.CardState

data class NoteWithCards(
    val note: Note,
    val cards: List<Card>,
) {
    val id: String get() = note.id
    val summary: Card?
        get() =
            cards
                .filter { it.state != CardState.NEW }
                .minByOrNull { it.dueAt ?: 0L }
                ?: cards.firstOrNull()
    val hasNew: Boolean get() = cards.any { it.state == CardState.NEW }

    fun hasDue(cutoff: Long): Boolean = cards.any { it.state != CardState.NEW && (it.dueAt ?: 0L) <= cutoff }
}
