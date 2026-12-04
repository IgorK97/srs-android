package com.example.srs.data.repository

import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.mapper.toDbId
import com.example.srs.domain.DayReviews
import com.example.srs.domain.DeckStats
import com.example.srs.domain.StatsRepository
import com.example.srs.domain.StudyQueue
import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.hash.HashCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

/**
 * Счётчики карточек — настоящие (SQL). Графики по дням пока заглушка, как и раньше.
 * TODO (когда появится FSRS): строить графики из таблицы review_log — группировка по дню
 * делается в Kotlin по review_date (так проще учесть часовой пояс).
 */
class RoomStatsRepository(
    db: SrsDatabase,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : StatsRepository {
    private val cards = db.cardDao()

    override fun observe(deckId: String): Flow<DeckStats> =
        flow {
            emitAll(cards.observeStatusCounts(deckId.toDbId(), clock(), MATURE_AFTER_MS))
        }.map { c ->
            val rnd = java.util.Random(deckId.hashCode().toLong())
            DeckStats(
                newCount = c.newCount,
                young = c.young,
                mature = c.mature,
                relearning = c.learning,
                reviews = List(31) { DayReviews(rnd.nextInt(60), rnd.nextInt(120), rnd.nextInt(100)) },
                added = List(31) { if (rnd.nextInt(4) == 0) 0 else rnd.nextInt(80) },
            )
        }

    private companion object {
        const val MATURE_AFTER_MS = 21 * StudyQueue.DAY
    }
}
