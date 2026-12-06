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
import com.example.srs.domain.utils.CardState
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
//        val deck = decks.get(deckId.toDbId())?.let(DeckMapper::toDomain) ?: return emptyList()
//        val cutoff = StudyQueue.endOfDay(now)
//        val due = cards.dueRows(deckId.toDbId(), cutoff, deck.configuration.reviewsPerDay)
//        val fresh = cards.newRows(deckId.toDbId(), deck.configuration.newPerDay)
//        return (due + fresh).map(CardMapper::toStudyCard)
        val id = deckId.toDbId()
        return db.withTransaction {
            val deck = decks.get(id)?.let(DeckMapper::toDomain) ?: return@withTransaction emptyList()
            val cutoff = StudyQueue.endOfDay(now)
            val dayStart = StudyQueue.startOfDay(now)
            // Лимиты - в день, из них вычитаетося то, что уже сделано сегодня. Поэтому очередь
            // одинаково пересобирается в любой момент и сама укорачивается или удлиняется
            // при смене лимитов
            val newLeft = StudyQueue.remainingNew(deck.configuration, cards.newIntroducedToday(id, dayStart))
            val reviewsLeft = StudyQueue.remainingReviews(deck.configuration, cards.reviewedToday(id, dayStart))

            val learning = cards.learningRows(id, cutoff)
            val review = if (reviewsLeft > 0) cards.reviewRows(id, cutoff, reviewsLeft) else emptyList()
            val fresh = if (newLeft > 0) cards.newRows(id, newLeft) else emptyList()
            ((learning + review).sortedBy { it.due ?: 0L } + fresh).map(CardMapper::toStudyCard)
        }
    }

    override suspend fun getStudyCards(ids: List<String>): List<StudyCard> {
        val byId =
            ids
                .map { it.toDbId() }
                .chunked(SQL_CHUNK)
                .flatMap { cards.getRows(it) }
                .map(CardMapper::toStudyCard)
                .associateBy { it.id }
        return ids.mapNotNull { byId[it] }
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
            lastReviewAt = before.lastReviewedAt.takeIf { it > 0 },
            reps = before.totalReps,
            lapses = before.lapses,
            factor = before.factor,
            learningStep = before.learningStep,
            schedulerData = before.schedulerData,
            logId = reviewLogId.toDbId(),
            now = clock(),
        )
    }

    override suspend fun rescheduleNotesToNow(noteIds: Set<String>) {
        val now = clock()
        db.withTransaction {
            noteIds
                .map {
                    it.toDbId()
                }.chunked(SQL_CHUNK)
                .forEach {
                    cards.rescheduleChunk(it, now)
                }
        }
    }

    override suspend fun setSchedule(
        cardId: String,
        state: CardState,
        dueAt: Long?,
        lastReviewedAt: Long?,
    ) = cards.setSchedule(
        cardId = cardId.toDbId(),
        statusId = CardMapper.statusId(state),
        queueId = CardMapper.queueId(state),
        due = dueAt,
        lastReviewAt = lastReviewedAt,
        now = clock(),
    )
}
