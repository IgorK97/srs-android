package com.example.srs.domain.services

import com.example.srs.domain.contracts.Scheduler
import com.example.srs.domain.models.Card
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckConfiguration
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.ScheduleResult
import com.example.srs.domain.utils.CardState
import com.example.srs.domain.utils.NoteState
import com.example.srs.domain.utils.Rating
import kotlin.math.max
import kotlin.math.min

class SimpleScheduler : Scheduler {
    override fun previewIntervals(
        card: Card,
        deck: Deck,
        now: Long,
    ): Map<Rating, Long> =
        Rating.values().associateWith { rating ->
            schedule(card, rating, deck, now).intervalMillis
        }

    override fun schedule(
        card: Card,
        rating: Rating,
        deck: Deck,
        now: Long,
    ): ScheduleResult {
        val settings = deck.configuration

        // вычисление фактического интервала (с учетом опозданий/ранних ответов)
        // если карточка новая, то интервал = 0, иначе — время с последнего ответа
        val actualInterval =
            if (card.lastReviewedAt > 0) {
                max(now - card.lastReviewedAt, 0)
            } else {
                0L
            }

        return when (card.state) {
            CardState.NEW, CardState.LEARNING, CardState.RELEARNING -> {
                handleLearning(card, rating, settings, now, actualInterval)
            }

            CardState.REPETITION -> {
                handleRepetition(card, rating, settings, now, actualInterval)
            }
        }
    }

    private fun handleLearning(
        card: Card,
        rating: Rating,
        settings: DeckConfiguration,
        now: Long,
        actualInterval: Long,
    ): ScheduleResult {
        var lastStep = settings.learningSteps.lastIndex
        var newLearningStep = min(max(card.learningStep, 0), lastStep.toLong())
        var newState = card.state
        var nextInterval = 0L

        when (rating) {
            Rating.AGAIN -> {
                newLearningStep = 0
                nextInterval = settings.learningSteps[0]
                newState = if (card.state == CardState.RELEARNING) CardState.RELEARNING else CardState.LEARNING
            }

            Rating.HARD -> {
                nextInterval = settings.learningSteps[(newLearningStep).toInt()]
                if (newState == CardState.NEW) newState = CardState.LEARNING
            }

            Rating.GOOD -> {
                newLearningStep++
                if (newLearningStep >= min(settings.maxCountSteps, settings.learningSteps.size.toLong())) {
                    newState = CardState.REPETITION
                    nextInterval = settings.graduatingInterval * DAY
                    // if note.lapses>0
                    // nextInterval = max(note.intervalMillis * 0.5, settings.minInterval) //выбрать потом другой коэффициент
                } else {
                    nextInterval = settings.learningSteps[(newLearningStep).toInt()]
                    if (newState == CardState.NEW) newState = CardState.LEARNING
                }
            }

            Rating.EASY -> {
                newState = CardState.REPETITION
                nextInterval = settings.easyInterval * DAY
                // if note.lapses>0
                // nextInterval = max(note.intervalMillis * 0.5, settings.minInterval) //выбрать потом другой коэффициент
            }
        }

        return ScheduleResult(
            state = newState,
            dueAt = now + nextInterval,
            intervalMillis = nextInterval,
            factor = card.factor,
            learningStep = newLearningStep,
            totalReps = card.totalReps + 1,
            lapses = card.lapses,
        )
    }

    private fun handleRepetition(
        card: Card,
        rating: Rating,
        settings: DeckConfiguration,
        now: Long,
        actualInterval: Long,
    ): ScheduleResult {
        var nextInterval = max(actualInterval, card.intervalMillis)
        var newState = CardState.REPETITION
        var newLearningStep = 0L
        var newEase = card.factor
        var lapses = card.lapses

        when (rating) {
            Rating.AGAIN -> {
                newState = CardState.RELEARNING
                newLearningStep = 0
                newEase = min(settings.maxEase, max(settings.minEase, newEase + settings.againDelta))
                nextInterval = settings.learningSteps[0]
                lapses = card.lapses + 1
            }

            Rating.HARD -> {
                newLearningStep = card.learningStep
                newEase = min(settings.maxEase, max(settings.minEase, newEase + settings.hardDelta))
                nextInterval = (nextInterval * newEase).toLong()
            }

            Rating.GOOD -> {
                newLearningStep = card.learningStep + 1
                nextInterval = (nextInterval * newEase).toLong()
            }

            Rating.EASY -> {
                newLearningStep = card.learningStep + 1
                newEase = min(settings.maxEase, newEase + settings.easyDelta)
                nextInterval = (nextInterval * newEase).toLong()
            }
        }

        if (rating != Rating.AGAIN) {
            nextInterval = nextInterval.coerceIn(settings.minInterval * DAY, settings.maxInterval * DAY)
        }
        return ScheduleResult(
            state = newState,
            dueAt = now + nextInterval,
            intervalMillis = nextInterval,
            factor = newEase,
            learningStep = newLearningStep,
            totalReps = card.totalReps + 1,
            lapses = lapses,
        )
    }

    private companion object {
        const val DAY = StudyQueue.DAY
    }
}
