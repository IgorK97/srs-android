package com.example.srs.domain.services

import com.example.srs.domain.models.Card
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckConfiguration
import com.example.srs.domain.models.DeckCounts
import com.example.srs.domain.utils.CardState
import java.util.Calendar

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

    fun counts(queue: List<Card>): DeckCounts =
        DeckCounts(
            learning = queue.count { it.state == CardState.LEARNING },
            new = queue.count { it.state == CardState.NEW },
            review = queue.count { it.state == CardState.REPETITION },
        )
}
