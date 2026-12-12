package com.example.srs.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.srs.data.db.DatabaseFactory
import com.example.srs.data.db.SrsDatabase
import com.example.srs.data.repository.RoomCardRepository
import com.example.srs.data.repository.RoomDeckRepository
import com.example.srs.data.repository.RoomNoteRepository
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.ScheduleResult
import com.example.srs.domain.utils.CardState
import com.example.srs.domain.utils.DeckType
import com.example.srs.domain.utils.Rating
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReviewHistoryDbTest {
    private lateinit var db: SrsDatabase
    private lateinit var decks: RoomDeckRepository
    private lateinit var notes: RoomNoteRepository
    private lateinit var cards: RoomCardRepository
    private val now = 1_700_000_000_000L

    @Before
    fun setUp() {
        db = DatabaseFactory.inMemory(ApplicationProvider.getApplicationContext<Context>())
        decks = RoomDeckRepository(db)
        notes = RoomNoteRepository(db) { now }
        cards = RoomCardRepository(db) { now }
    }

    @After
    fun tearDown() = db.close()

    private fun count(table: String): Long =
        db.query("SELECT COUNT(*) FROM $table", null).use {
            it.moveToFirst()
            it.getLong(0)
        }

    @Test
    fun seedFillsLookupTables() {
        val expected =
            mapOf(
                "deck_types" to 2L,
                "note_types" to 2L,
                "statuses" to 4L,
                "queues" to 3L,
                "review_types" to 3L,
                "answer_types" to 4L,
                "collection" to 1L,
            )
        expected.forEach { (table, n) -> assertEquals(table, n, count(table)) }
    }

    @Test
    fun newNoteGetsTwoNewCards() =
        runBlocking {
            val deckId = decks.createDeck("Test", DeckType.REGULAR, null)
            notes.create(Note(deckId = deckId, front = "a", back = "b", createdAt = now))

            val noteCards =
                notes
                    .getNotes(deckId)
                    .single()
                    .cards
                    .sortedBy { it.ordinal }

            assertEquals(listOf(0, 1), noteCards.map { it.ordinal })
            assertTrue(noteCards.all { it.state == CardState.NEW && it.dueAt == null })
        }

    @Test
    fun undoRemovesReviewFromHistory() =
        runBlocking {
            val deckId = decks.createDeck("Test", DeckType.REGULAR, null)
            notes.create(Note(deckId = deckId, front = "a", back = "b", createdAt = now))
            val card =
                notes
                    .getNotes(deckId)
                    .single()
                    .cards
                    .first()
            val result =
                ScheduleResult(
                    state = CardState.LEARNING,
                    dueAt = now + 60_000,
                    intervalMillis = 0,
                    factor = 2.5,
                    learningStep = 1,
                    totalReps = 1,
                    lapses = 0,
                )

            val logId = cards.applyReview(card.id, Rating.GOOD, timeTakenMs = 1_500, reviewedAt = now, result = result)
            assertEquals(1L, count("review_log"))

            cards.undoReview(card, logId)

            assertEquals(0L, count("review_log"))
        }
}
