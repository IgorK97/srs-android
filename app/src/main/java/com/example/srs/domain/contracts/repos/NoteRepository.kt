package com.example.srs.domain.contracts.repos

import com.example.srs.domain.models.CardList
import com.example.srs.domain.models.CardSort
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.NoteFilter
import com.example.srs.domain.models.NoteWithCards
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(deckId: String): Flow<List<NoteWithCards>>

    fun getNotes(deckId: String): List<NoteWithCards>

    suspend fun getNote(id: String): Note?

    suspend fun create(note: Note): String

    suspend fun update(note: Note)

    suspend fun delete(ids: Set<String>)

    fun observeCardList(
        deckId: String,
        filter: NoteFilter,
        sort: CardSort,
        query: String,
    ): Flow<CardList>

    suspend fun move(
        ids: Set<String>,
        deckId: String,
    )
}
