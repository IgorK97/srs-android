// package com.example.srs.data
//
// import android.content.Context
// import androidx.test.core.app.ApplicationProvider
// import androidx.test.ext.junit.runners.AndroidJUnit4
// import com.example.srs.data.db.DatabaseFactory
// import com.example.srs.data.db.SrsDatabase
// import com.example.srs.data.repository.RoomDeckRepository
// import com.example.srs.data.repository.RoomNoteRepository
// import com.example.srs.domain.Note
// import com.example.srs.domain.utils.DeckType
// import com.example.srs.domain.utils.NO_ID
// import com.example.srs.domain.utils.newId
// import kotlinx.coroutines.flow.first
// import kotlinx.coroutines.runBlocking
// import org.junit.After
// import org.junit.Assert.assertEquals
// import org.junit.Before
// import org.junit.Test
// import org.junit.runner.RunWith
//
// @RunWith(AndroidJUnit4::class)
// class RepositoryDbTest {
//    private lateinit var db: SrsDatabase
//    private lateinit var decks: RoomDeckRepository
//    private lateinit var notes: RoomNoteRepository
//    private val now = 1_700_000_000_000L
//
//    @Before
//    fun setUp() {
//        db = DatabaseFactory.inMemory(ApplicationProvider.getApplicationContext<Context>())
//        decks = RoomDeckRepository(db) { now }
//        notes = RoomNoteRepository(db) { now }
//    }
//
//    @After
//    fun tearDown() = db.close()
//
//    @Test
//    fun seedFillsLookups() {
//        val n =
//            db.query("SELECT COUNT(*) FROM statuses", null).use {
//                it.moveToFirst()
//                it.getInt(0)
//            }
//        assertEquals(4, n)
//    }
//
//    @Test fun newNoteIsInQueueAndDeckCounter() =
//        runBlocking {
//            val deckId = decks.createDeck("Test", DeckType.REGULAR, null)
//            notes.save(Note(deckId = deckId, front = "a", back = "b", createdAt = now))
//            assertEquals(1, notes.getStudyQueue(deckId, now).size)
//            assertEquals(
//                1,
//                decks
//                    .observeDecks()
//                    .first()
//                    .single()
//                    .counts.new,
//            )
//        }
//
//    @Test fun emptyDeckIdGivesEmptyQueue() =
//        runBlocking {
//            // documents the "nothing due" symptom
//            assertEquals(0, notes.getStudyQueue(NO_ID, now).size)
//        }
//
//    @Test(expected = IllegalStateException::class)
//    fun saveIntoMissingDeckThrows(): Unit =
//        runBlocking {
//            notes.save(Note(deckId = newId(), front = "a", back = "b"))
//        }
// }
