package com.example.srs.data.repository

import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.db.entity.lookups.constants.ReviewTypeIds
import com.example.srs.data.mappers.toDbId
import com.example.srs.domain.contracts.repos.StatsRepository
import com.example.srs.domain.models.DayAdded
import com.example.srs.domain.models.DayReviews
import com.example.srs.domain.models.DeckStats
import com.example.srs.domain.services.StudyQueue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class RoomStatsRepository(
    db: SrsDatabase,
    private val clock: () -> Long = { System.currentTimeMillis() }, // для теста оставил
) : StatsRepository {
    private val cards = db.cardDao()
    val matureInterval = 21 * StudyQueue.DAY

    override fun observe(deckId: String): Flow<DeckStats> {
        val zone = ZoneId.systemDefault()
        // Instant представляет момент времени в UTC по заданным миллисекундам
        val today = Instant.ofEpochMilli(clock()).atZone(zone).toLocalDate() // либо LocalDate.now()
        val days = mutableListOf<LocalDate>()
        for (daysAgo in (DeckStats.DAYS - 1) downTo 0) {
            days.add(today.minusDays(daysAgo.toLong()))
        }
        val since =
            days
                .first()
                .atStartOfDay(zone)
                .toInstant()
                .toEpochMilli()
        val id = deckId.toDbId()
        return combine(
            cards.observeStatusCounts(id, matureInterval),
            cards.observeCreatedSince(id, since),
            cards.observeReviewsSince(id, since),
        ) { counts, created, reviews ->
            val createdByDay = mutableMapOf<LocalDate, Int>()
            for (millis in created) {
                val day = millis.toDay(zone)
                val currentCount = createdByDay[day] ?: 0
                createdByDay[day] = currentCount + 1
            }
            val reviewsByDay = reviews.groupBy { it.reviewDate.toDay(zone) }

            DeckStats(
                newCount = counts.newCount,
                young = counts.young,
                mature = counts.mature,
                relearning = counts.learning,
                reviews =
                    days.map { day ->
                        val rows = reviewsByDay[day].orEmpty()
                        DayReviews(
                            day = day,
                            learn = rows.count { it.reviewTypeId == ReviewTypeIds.LEARNING },
                            relearn = rows.count { it.reviewTypeId == ReviewTypeIds.RELEARNING },
                            review = rows.count { it.reviewTypeId == ReviewTypeIds.REPETITION },
                        )
                    },
                added = days.map { DayAdded(it, createdByDay[it] ?: 0) },
            )
        }
    }

    private fun Long.toDay(zone: ZoneId): LocalDate = Instant.ofEpochMilli(this).atZone(zone).toLocalDate()
}
