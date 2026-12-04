package com.example.srs.domain.services

import com.example.srs.domain.contracts.Scheduler
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckConfiguration
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.ScheduleResult
import com.example.srs.domain.utils.NoteState
import com.example.srs.domain.utils.Rating
import kotlin.math.max
import kotlin.math.min

class SimpleScheduler : Scheduler {
    override fun previewIntervals(
        note: Note,
        deck: Deck,
        now: Long,
    ): Map<Rating, Long> =
        Rating.values().associateWith { rating ->
            schedule(note, rating, deck, now).intervalMillis
        }

    override fun schedule(
        note: Note,
        rating: Rating,
        deck: Deck,
        now: Long,
    ): ScheduleResult {
        val settings = deck.configuration

        // вычисление фактического интервала (с учетом опозданий/ранних ответов)
        // если карточка новая, то интервал = 0, иначе — время с последнего ответа
        val actualInterval =
            if (note.lastReviewedAt > 0) {
                max(now - note.lastReviewedAt, 0)
            } else {
                0L
            }

        return when (note.state) {
            NoteState.NEW, NoteState.LEARNING, NoteState.RELEARNING -> {
                handleLearning(note, rating, settings, now, actualInterval)
            }

            NoteState.REPETITION -> {
                handleRepetition(note, rating, settings, now, actualInterval)
            }
        }
    }

    private fun handleLearning(
        note: Note,
        rating: Rating,
        settings: DeckConfiguration,
        now: Long,
        actualInterval: Long,
    ): ScheduleResult {
        var newLearningStep = min(max(note.learningStep, 0), 5)
        var newState = note.state
        var nextInterval = 0L

        when (rating) {
            Rating.AGAIN -> {
                newLearningStep = 0
                nextInterval = settings.learningSteps[0]
                newState = if (note.state == NoteState.RELEARNING) NoteState.RELEARNING else NoteState.LEARNING
            }

            Rating.HARD -> {
                nextInterval = settings.learningSteps[(newLearningStep).toInt()]
            }

            Rating.GOOD -> {
                newLearningStep++
                if (newLearningStep >= settings.maxCountSteps) {
                    newState = NoteState.REPETITION
                    nextInterval = settings.graduatingInterval
                    // if note.lapses>0
                    // nextInterval = max(note.intervalMillis * 0.5, settings.minInterval) //выбрать потом другой коэффициент
                } else {
                    nextInterval = settings.learningSteps[(newLearningStep).toInt()]
                }
            }

            Rating.EASY -> {
                newState = NoteState.REPETITION
                nextInterval = settings.easyInterval
                // if note.lapses>0
                // nextInterval = max(note.intervalMillis * 0.5, settings.minInterval) //выбрать потом другой коэффициент
            }
        }

        return ScheduleResult(
            state = newState,
            dueAt = now + nextInterval,
            intervalMillis = nextInterval,
            factor = note.factor,
            learningStep = newLearningStep,
            totalReps = note.totalReps + 1,
            lapses = note.lapses,
        )
    }

    private fun handleRepetition(
        note: Note,
        rating: Rating,
        settings: DeckConfiguration,
        now: Long,
        actualInterval: Long,
    ): ScheduleResult {
        var nextInterval = max(actualInterval, note.intervalMillis)
        var newState = NoteState.REPETITION
        var newLearningStep = 0L
        var newEase = note.factor
        var lapses = note.lapses

        when (rating) {
            Rating.AGAIN -> {
                newState = NoteState.RELEARNING
                newLearningStep = 0
                newEase = min(settings.maxEase, max(settings.minEase, newEase + settings.againDelta))
                nextInterval = settings.learningSteps[0]
                lapses = note.lapses + 1
            }

            Rating.HARD -> {
                newLearningStep = note.learningStep
                newEase = min(settings.maxEase, max(settings.minEase, newEase + settings.hardDelta))
                nextInterval = (nextInterval * newEase).toLong()
            }

            Rating.GOOD -> {
                newLearningStep = note.learningStep + 1
                nextInterval = (nextInterval * newEase).toLong()
            }

            Rating.EASY -> {
                newLearningStep = note.learningStep + 1
                newEase = min(settings.maxEase, newEase + settings.easyDelta)
                nextInterval = (nextInterval * newEase).toLong()
            }
        }

        nextInterval = nextInterval.coerceIn(settings.minInterval, settings.maxInterval)
        return ScheduleResult(
            state = newState,
            dueAt = now + nextInterval,
            intervalMillis = nextInterval,
            factor = newEase,
            learningStep = newLearningStep,
            totalReps = note.totalReps + 1,
            lapses = lapses,
        )
    }
}
