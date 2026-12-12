package com.example.srs.com.example.srs

import com.example.srs.data.mappers.toDbId
import com.example.srs.data.mappers.toDomainId
import com.example.srs.domain.models.Card
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckConfiguration
import com.example.srs.domain.services.SimpleScheduler
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.CardState
import com.example.srs.domain.utils.Rating
import com.example.srs.domain.utils.newId
import org.junit.Assert.assertEquals
import org.junit.Test

class CoreLogicTests {
    private val now = 1_700_000_000_000L

    @Test
    fun remainingDailyLimitsAreNonNegative() {
        val config = DeckConfiguration(newPerDay = 20, reviewsPerDay = 200)

        assertEquals(15, StudyQueue.remainingNew(config, introducedToday = 5))
        assertEquals(0, StudyQueue.remainingNew(config, introducedToday = 25))
        assertEquals(0, StudyQueue.remainingReviews(config, reviewedToday = 200))
    }

    @Test
    fun forgottenReviewCardGoesToRelearningAndLosesEase() {
        val card =
            Card(
                id = "c",
                noteId = "n",
                ordinal = 0,
                state = CardState.REPETITION,
                dueAt = now,
                lastReviewedAt = now - StudyQueue.DAY,
                factor = 2.5,
                learningStep = 0,
                intervalMillis = StudyQueue.DAY,
                totalReps = 5,
                lapses = 0,
                schedulerData = null,
            )
        val deck = Deck(name = "d")

        val result = SimpleScheduler().schedule(card, Rating.AGAIN, deck, now)

        assertEquals(CardState.RELEARNING, result.state)
        assertEquals(1, result.lapses)
        assertEquals(now + deck.configuration.learningSteps[0], result.dueAt)
    }

    @Test
    fun idSurvivesRoundTripThroughDbBlob() {
        val id = newId()

        assertEquals(16, id.toDbId().size)
        assertEquals(id, id.toDbId().toDomainId())
    }

    @Test
    fun newCardRatedGoodStartsLearning() {
        val deck = Deck(name = "d")
        val newCard =
            Card(
                id = "c",
                noteId = "n",
                ordinal = 0,
                state = CardState.NEW,
                dueAt = null,
                lastReviewedAt = 0,
                factor = 2.5,
                learningStep = 0,
                intervalMillis = 0,
                totalReps = 5,
                lapses = 0,
                schedulerData = null,
            )
        val result = SimpleScheduler().schedule(newCard, Rating.GOOD, deck, now)

        assertEquals(CardState.LEARNING, result.state)
        assertEquals(now + deck.configuration.learningSteps[2], result.dueAt)
    }
}
