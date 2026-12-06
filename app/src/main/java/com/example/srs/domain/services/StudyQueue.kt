package com.example.srs.domain.services

import com.example.srs.domain.models.Card
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckConfiguration
import com.example.srs.domain.models.DeckCounts
import com.example.srs.domain.models.Note
import com.example.srs.domain.utils.CardState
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

    fun startOfDay(now: Long): Long {
        val c = Calendar.getInstance()
        c.timeInMillis = now
        c.set(Calendar.HOUR_OF_DAY, 0)
        c.set(Calendar.MINUTE, 0)
        c.set(Calendar.SECOND, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    // сколько новых карточек еще можно показать сегодня (лимит минус уже начатые сегодня)
    fun remainingNew(
        config: DeckConfiguration,
        introducedToday: Int,
    ): Int = (config.newPerDay - introducedToday).coerceAtLeast(0)

    // сколько повторений еще доступно сегодня (лимит минус уже сделанные сегодня)
    fun remainingReviews(
        config: DeckConfiguration,
        reviewedToday: Int,
    ): Int = (config.reviewsPerDay - reviewedToday).coerceAtLeast(0)

    fun build(
        cards: List<Card>,
        deck: Deck,
        now: Long,
        createdAt: (Card) -> Long = { 0L },
    ): List<Card> {
        val cutoff = endOfDay(now)
        val due =
            cards
                .filter { it.state != CardState.NEW && (it.dueAt ?: 0L) <= cutoff }
                .sortedBy { it.dueAt ?: 0L }
                .take(deck.configuration.reviewsPerDay)
        val fresh =
            cards
                .filter { it.state == CardState.NEW }
//                .sortedBy { it.createdAt }
                .sortedWith(compareBy<Card> { createdAt(it) }.thenBy { it.ordinal })
                .take(deck.configuration.newPerDay)
        return due + fresh
    }

    fun counts(queue: List<Card>): DeckCounts =
        DeckCounts(
            learning = queue.count { it.state == CardState.LEARNING },
            new = queue.count { it.state == CardState.NEW },
            review = queue.count { it.state == CardState.REPETITION },
        )
}
