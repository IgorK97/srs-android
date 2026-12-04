package com.example.srs.domain.models

import com.example.srs.domain.utils.NoteState

data class ScheduleResult(
    val state: NoteState,
    val dueAt: Long?,
    val intervalMillis: Long,
    val factor: Double,
    val learningStep: Long,
    val schedulerData: String? = null,
    val totalReps: Long,
    val lapses: Long,
)
