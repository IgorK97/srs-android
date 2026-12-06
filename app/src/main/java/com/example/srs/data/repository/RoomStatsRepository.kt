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
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * TODO: доработать по часовым поясам (перевод в UTC всегда и везде сделать)
 */
class RoomStatsRepository(
    db: SrsDatabase,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : StatsRepository {
    private val cards = db.cardDao()

    override fun observe(deckId: String): Flow<DeckStats> =
        flow {
            val zone = ZoneId.systemDefault()
            val today = Instant.ofEpochMilli(clock()).atZone(zone).toLocalDate()
            val days = List(DeckStats.DAYS) { today.minusDays((DeckStats.DAYS - 1 - it).toLong()) }
            val since =
                days
                    .first()
                    .atStartOfDay(zone)
                    .toInstant()
                    .toEpochMilli()
            val id = deckId.toDbId()
            emitAll(
                combine(
                    cards.observeStatusCounts(id, MATURE_AFTER_MS),
                    cards.observeCreatedSince(id, since),
                    cards.observeReviewsSince(id, since),
                ) { counts, created, reviews ->
                    val createdByDay = created.groupingBy { it.toDay(zone) }.eachCount()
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
                                    learn = rows.count { it.reviewTypeId == ReviewTypeIds.LEARN },
                                    relearn = rows.count { it.reviewTypeId == ReviewTypeIds.RELEARN },
                                    review = rows.count { it.reviewTypeId == ReviewTypeIds.REVIEW },
                                )
                            },
                        added = days.map { DayAdded(it, createdByDay[it] ?: 0) },
                    )
                },
            )
        }

    private fun Long.toDay(zone: ZoneId): LocalDate = Instant.ofEpochMilli(this).atZone(zone).toLocalDate()

    private companion object {
        const val MATURE_AFTER_MS = 21 * StudyQueue.DAY
    }
}
