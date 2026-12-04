package com.example.srs.domain.models

import com.example.srs.domain.utils.NO_ID
import com.example.srs.domain.utils.NoteState

/**
 * Запись (заметка). В языковой колоде [front] — изучаемое слово, [back] — перевод.
 */
data class Note(
    val id: String = NO_ID,
    val deckId: String,
    val front: String,
    val back: String,
    val ipa: String = "",
    val state: NoteState = NoteState.NEW,
    val dueAt: Long? = null,
    val schedulerData: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val lastReviewedAt: Long = 0,
    val factor: Double = 2.5,
    val learningStep: Long = 0,
    val intervalMillis: Long = 0,
    val totalReps: Long,
    val lapses: Long,
)
