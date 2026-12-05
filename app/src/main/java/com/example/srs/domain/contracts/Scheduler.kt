package com.example.srs.domain.contracts

import com.example.srs.domain.models.Card
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.ScheduleResult
import com.example.srs.domain.utils.Rating

/** Алгоритм интервального повторения. Сейчас — заглушка, потом — FSRS. */
interface Scheduler {
    /** Интервалы, которые покажут кнопки «Снова/Трудно/Хорошо/Легко». */
    fun previewIntervals(
        card: Card,
        deck: Deck,
        now: Long,
    ): Map<Rating, Long>

    fun schedule(
        card: Card,
        rating: Rating,
        deck: Deck,
        now: Long,
    ): ScheduleResult
}
