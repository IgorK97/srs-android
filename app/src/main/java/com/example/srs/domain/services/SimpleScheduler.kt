package com.example.srs.domain.services

import com.example.srs.domain.Deck
import com.example.srs.domain.Note
import com.example.srs.domain.NoteState
import com.example.srs.domain.Rating
import com.example.srs.domain.ScheduleResult
import com.example.srs.domain.Scheduler
import com.example.srs.domain.StudyQueue

class SimpleScheduler : Scheduler {
    private val steps =
        mapOf(
            Rating.AGAIN to StudyQueue.MINUTE,
            Rating.HARD to 5 * StudyQueue.MINUTE,
            Rating.GOOD to 10 * StudyQueue.MINUTE,
            Rating.EASY to 3 * StudyQueue.DAY,
        )

    override fun previewIntervals(
        note: Note,
        deck: Deck,
    ): Map<Rating, Long> = steps

    override fun schedule(
        note: Note,
        rating: Rating,
        deck: Deck,
        now: Long,
    ): ScheduleResult {
        val interval = steps.getValue(rating)
        return ScheduleResult(
            state = if (rating == Rating.EASY) NoteState.REVIEW else NoteState.LEARNING,
            dueAt = now + interval,
            intervalMillis = interval,
        )
    }
}
