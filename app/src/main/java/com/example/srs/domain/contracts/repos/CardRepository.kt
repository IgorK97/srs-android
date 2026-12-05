package com.example.srs.domain.contracts.repos

import com.example.srs.domain.models.Card
import com.example.srs.domain.models.ScheduleResult
import com.example.srs.domain.models.StudyCard
import com.example.srs.domain.utils.CardState
import com.example.srs.domain.utils.Rating

interface CardRepository {
    suspend fun getStudyQueue(
        deckId: String,
        now: Long,
    ): List<StudyCard>

    suspend fun getStudyCards(ids: List<String>): List<StudyCard>

    suspend fun applyReview(
        cardId: String,
        rating: Rating,
        timeTakenMs: Long,
        reviewedAt: Long,
        result: ScheduleResult,
    ): String

    suspend fun undoReview(
        before: Card,
        reviewLogId: String,
    )

    suspend fun rescheduleNotesToNow(noteIds: Set<String>)

    suspend fun setSchedule(
        cardId: String,
        state: CardState,
        dueAt: Long?,
        lastReviewedAt: Long?,
    )
}
