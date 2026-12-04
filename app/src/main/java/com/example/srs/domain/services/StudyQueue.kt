package com.example.srs.domain.services

import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckCounts
import com.example.srs.domain.models.Note
import com.example.srs.domain.utils.NoteState
import java.util.Calendar

/** Чистые правила «что учить сегодня». Не зависят от хранилища. */
object StudyQueue {
    const val MINUTE = 60_000L
    const val DAY = 86_400_000L

    fun endOfDay(now: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = now
        c.set(Calendar.HOUR_OF_DAY, 23)
        c.set(Calendar.MINUTE, 59)
        c.set(Calendar.SECOND, 59)
        c.set(Calendar.MILLISECOND, 999)
        return c.timeInMillis
    }

    fun build(
        notes: List<Note>,
        deck: Deck,
        now: Long,
    ): List<Note> {
        val cutoff = endOfDay(now)
        val due =
            notes
                .filter { it.state != NoteState.NEW && (it.dueAt ?: 0L) <= cutoff }
                .sortedBy { it.dueAt ?: 0L }
                .take(deck.configuration.reviewsPerDay)
        val fresh =
            notes
                .filter { it.state == NoteState.NEW }
                .sortedBy { it.createdAt }
                .take(deck.configuration.newPerDay)
        return due + fresh
    }

    fun counts(queue: List<Note>): DeckCounts =
        DeckCounts(
            learning = queue.count { it.state == NoteState.LEARNING },
            new = queue.count { it.state == NoteState.NEW },
            review = queue.count { it.state == NoteState.REPETITION },
        )
}
