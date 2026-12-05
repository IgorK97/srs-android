package com.example.srs.data.mappers

import android.health.connect.datatypes.ExerciseCompletionGoal
import com.example.srs.data.db.dao.rows.CardRow
import com.example.srs.data.db.entity.lookups.constants.QueueIds
import com.example.srs.data.db.entity.lookups.constants.StatusIds
import com.example.srs.domain.models.Card
import com.example.srs.domain.models.StudyCard
import com.example.srs.domain.utils.CardState
import com.example.srs.domain.utils.Rating
import kotlin.math.max

internal object CardMapper {
    fun statusId(state: CardState): Int =
        when (state) {
            CardState.NEW -> StatusIds.NEW
            CardState.LEARNING -> StatusIds.LEARNING
            CardState.REPETITION -> StatusIds.REVIEW
            CardState.RELEARNING -> StatusIds.RELEARNING
        }

    fun queueId(state: CardState): Int =
        when (state) {
            CardState.NEW -> QueueIds.NEW
            CardState.LEARNING -> QueueIds.LEARNING
            CardState.REPETITION -> QueueIds.REVIEW
            CardState.RELEARNING -> QueueIds.LEARNING
        }

    fun state(statusId: Int): CardState =
        when (statusId) {
            StatusIds.NEW -> CardState.NEW
            StatusIds.LEARNING -> CardState.LEARNING
            StatusIds.REVIEW -> CardState.REPETITION
            StatusIds.RELEARNING -> CardState.RELEARNING
            else -> error("Неизвестный статус=$statusId")
        }

    fun answerTypeId(rating: Rating): Int = rating.ordinal + 1

    private fun interval(
        state: CardState,
        due: Long?,
        lastReviewAt: Long?,
    ): Long = if (state == CardState.NEW || due == null || lastReviewAt == null) 0L else max(due - lastReviewAt, 0L)

    fun toDomain(r: CardRow): Card {
        val state = state(r.statusId)
        return Card(
            id = r.cardId.toDomainId(),
            noteId = r.noteId.toDomainId(),
            ordinal = r.ordinal,
            state = state,
            dueAt = r.due,
            lastReviewedAt = r.lastReviewAt ?: 0L,
            factor = r.factor,
            learningStep = r.learningStep,
            intervalMillis = interval(state, r.due, r.lastReviewAt),
            totalReps = r.reps,
            lapses = r.lapses,
            schedulerData = r.schedulerData,
        )
    }

    fun toStudyCard(r: CardRow): StudyCard = StudyCard(card = toDomain(r), note = NoteMapper.toDomain(r))
}
