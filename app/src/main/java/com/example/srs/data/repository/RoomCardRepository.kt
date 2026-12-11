package com.example.srs.data.repository

import androidx.room.withTransaction
import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.db.entity.lookups.constants.SQL_CHUNK
import com.example.srs.data.mappers.CardMapper
import com.example.srs.data.mappers.DeckMapper
import com.example.srs.data.mappers.toDbId
import com.example.srs.domain.contracts.repos.CardRepository
import com.example.srs.domain.models.Card
import com.example.srs.domain.models.ScheduleResult
import com.example.srs.domain.models.StudyCard
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.Rating
import com.example.srs.domain.utils.newId

class RoomCardRepository(
    private val db: SrsDatabase,
    private val clock: () -> Long = { System.currentTimeMillis() },
) : CardRepository {
    private val cards = db.cardDao()
    private val decks = db.deckDao()

    override suspend fun getStudyQueue(
        deckId: String,
        now: Long,
    ): List<StudyCard> {
        val id = deckId.toDbId()
        return db.withTransaction {
            val deckEntity = decks.get(id) ?: return@withTransaction emptyList()
            val deck = DeckMapper.toDomain(deckEntity)

            val endOfDay = StudyQueue.endOfDay(now)
            val startOfDay = StudyQueue.startOfDay(now)

            val newLeft = StudyQueue.remainingNew(deck.configuration, cards.newIntroducedToday(id, startOfDay))
            val reviewsLeft = StudyQueue.remainingReviews(deck.configuration, cards.reviewedToday(id, startOfDay))

            val learning = cards.learningRows(id, endOfDay)
            val review = if (reviewsLeft > 0) cards.reviewRows(id, endOfDay, reviewsLeft) else emptyList()
            val fresh = if (newLeft > 0) cards.newRows(id, newLeft) else emptyList()

            var finalCol = learning + review
            finalCol = finalCol.sortedBy { elem -> elem.due ?: 0L } + fresh
            finalCol.map { elem -> CardMapper.toStudyCard(elem) }
        }
    }

    override suspend fun getStudyCards(ids: List<String>): List<StudyCard> {
        val byIds = ids.map { it.toDbId() }
        val cards = cards.getRows(byIds).map { cardItem -> CardMapper.toStudyCard(cardItem) }
        return cards
    }

    override suspend fun applyReview(
        cardId: String,
        rating: Rating,
        timeTakenMs: Long,
        reviewedAt: Long,
        result: ScheduleResult,
    ): String {
        val logId = newId()
        cards.applyReview(
            cardId = cardId.toDbId(),
            answerTypeId = CardMapper.answerTypeId(rating),
            timeTakenMs = timeTakenMs,
            newStatusId = CardMapper.statusId(result.state),
            newQueueId = CardMapper.queueId(result.state),
            due = result.dueAt,
            schedulerData = result.schedulerData,
            reps = result.totalReps,
            lapses = result.lapses.toInt(),
            factor = result.factor,
            learningStep = result.learningStep,
            now = reviewedAt,
            logId = logId.toDbId(),
        )
        return logId
    }

    override suspend fun undoReview(
        before: Card,
        reviewLogId: String,
    ) {
        cards.undoReview(
            cardId = before.id.toDbId(),
            statusId =
                CardMapper.statusId(before.state),
            queueId = CardMapper.queueId(before.state),
            due = before.dueAt,
            lastReviewAt = if (before.lastReviewedAt > 0) before.lastReviewedAt else null,
            reps = before.totalReps,
            lapses = before.lapses,
            factor = before.factor,
            learningStep = before.learningStep,
            schedulerData = before.schedulerData,
            logId = reviewLogId.toDbId(),
            now = clock(),
        )
    }
}
