package com.example.srs.domain

import com.example.srs.ui.navigation.toIdBytes
import com.example.srs.ui.navigation.toRouteId
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class StudyQueueTest {
    private val deck = Deck(name = "d", newPerDay = 1, reviewsPerDay = 10)

    private fun note(
        front: String,
        state: NoteState,
        due: Long?,
        created: Long = 0,
    ) = Note(deckId = NO_ID, front = front, back = "", state = state, dueAt = due, createdAt = created)

    @Test
    fun overdueFirst_thenNewLimitedByNewPerDay() {
        val now = 1_700_000_000_000L
        val q =
            StudyQueue.build(
                listOf(
                    note("future", NoteState.REVIEW, now + 3 * StudyQueue.DAY),
                    note("late", NoteState.REVIEW, now - StudyQueue.DAY),
                    note("n1", NoteState.NEW, null, created = 1),
                    note("n2", NoteState.NEW, null, created = 2),
                ),
                deck,
                now,
            )
        assertEquals(listOf("late", "n1"), q.map { it.front })
    }

    @Test fun idSurvivesRoute() {
        val id = newId()
        assertArrayEquals(id, id.toRouteId().toIdBytes())
        assertArrayEquals(NO_ID, null.toIdBytes())
    }
}
