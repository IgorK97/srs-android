package com.example.srs.domain.contracts.repos

import com.example.srs.domain.models.Note
import com.example.srs.domain.models.ScheduleResult
import com.example.srs.domain.utils.Rating
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(deckId: String): Flow<List<Note>>

    suspend fun getNote(id: String): Note?

    /** id пустой (NO_ID) → создать, иначе обновить. Возвращает id. */
    suspend fun save(note: Note): String

    suspend fun delete(ids: Set<String>)

    suspend fun move(
        ids: Set<String>,
        deckId: String,
    )

    suspend fun rescheduleToNow(ids: Set<String>)

    suspend fun getStudyQueue(
        deckId: String,
        now: Long,
    ): List<Note>

    suspend fun applyReview(
        noteId: String,
        rating: Rating,
        timeTakenMs: Long,
        result: ScheduleResult,
    )
}
