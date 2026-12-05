package com.example.srs.domain.models

import com.example.srs.domain.utils.CardState

data class ScheduleResult(
    val state: CardState,
    val dueAt: Long?,
    val intervalMillis: Long,
    val factor: Double,
    val learningStep: Long,
    val schedulerData: String? = null,
    val totalReps: Long,
    val lapses: Int,
)
