package com.example.srs.domain.models

import com.example.srs.domain.utils.CardState

enum class CardDirection {
    FORWARD, // спрашиваем лицевую сторону, отвечаем оборотной
    REVERSE, // спрашиваем оборотную сторону, отвечаем лицевой
}

data class Card(
    val id: String,
    val noteId: String,
    val ordinal: Int,
    val state: CardState,
    val dueAt: Long?,
    val lastReviewedAt: Long,
    val factor: Double,
    val learningStep: Long,
    val intervalMillis: Long,
    val totalReps: Long,
    val lapses: Int,
    val schedulerData: String?,
) {
    val direction: CardDirection get() = if (ordinal == 0) CardDirection.FORWARD else CardDirection.REVERSE

    fun withResult(
        r: ScheduleResult,
        reviewedAt: Long,
    ): Card =
        copy(
            state = r.state,
            dueAt = r.dueAt,
            lastReviewedAt = reviewedAt,
            factor = r.factor,
            learningStep = r.learningStep,
            intervalMillis = r.intervalMillis,
            totalReps = r.totalReps,
            lapses = r.lapses,
            schedulerData = r.schedulerData,
        )
}
