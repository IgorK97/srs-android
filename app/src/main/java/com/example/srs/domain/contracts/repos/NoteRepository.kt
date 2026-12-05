package com.example.srs.domain.contracts.repos

import com.example.srs.domain.models.Note
import com.example.srs.domain.models.NoteWithCards
import com.example.srs.domain.models.ScheduleResult
import com.example.srs.domain.utils.Rating
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(deckId: String): Flow<List<NoteWithCards>>

    suspend fun getNote(id: String): Note?

    suspend fun create(note: Note): String

    suspend fun update(note: Note)

    suspend fun delete(ids: Set<String>)

    suspend fun move(
        ids: Set<String>,
        deckId: String,
    )
}
