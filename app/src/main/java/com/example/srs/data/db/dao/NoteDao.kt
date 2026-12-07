package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.srs.data.db.entity.core.CardEntity
import com.example.srs.data.db.entity.core.NoteEntity
import com.example.srs.data.db.entity.lookups.constants.Usn

/**
 * DAO — абстрактный класс (а не interface), потому что в нём есть методы с @Transaction и телом.
 * Такие методы должны быть `open`.
 */
@Dao
abstract class NoteDao {
    @Query("SELECT * FROM notes WHERE note_id = :noteId")
    abstract suspend fun get(noteId: ByteArray): NoteEntity?

    @Insert
    abstract suspend fun insertNote(note: NoteEntity)

    @Insert
    abstract suspend fun insertCards(cards: List<CardEntity>)

    @Transaction
    open suspend fun insertWithCards(
        note: NoteEntity,
        cards: List<CardEntity>,
    ) {
        insertNote(note)
        insertCards(cards)
    }

    @Query(
        "UPDATE notes SET note_type_id = :noteTypeId, deck_id = :deckId, fields = :fields, " +
            "modified = :now, usn = ${Usn.PENDING} WHERE note_id = :noteId",
    )
    abstract suspend fun updateNote(
        noteId: ByteArray,
        noteTypeId: Int,
        deckId: ByteArray,
        fields: String,
        now: Long,
    )

    @Query(
        "UPDATE notes SET note_type_id = :noteTypeId, modified = :now, usn = ${Usn.PENDING} " +
            "WHERE deck_id = :deckId AND note_type_id <> :noteTypeId",
    )
    abstract suspend fun setTypeForDeck(
        deckId: ByteArray,
        noteTypeId: Int,
        now: Long,
    )

    @Query("DELETE FROM notes WHERE note_id IN (:ids)")
    abstract suspend fun deleteChunk(ids: List<ByteArray>)

    @Query(
        "UPDATE notes SET deck_id = :deckId, note_type_id = :noteTypeId, modified = :now, " +
            "usn = ${Usn.PENDING} WHERE note_id IN (:ids)",
    )
    abstract suspend fun moveChunk(
        ids: List<ByteArray>,
        deckId: ByteArray,
        noteTypeId: Int,
        now: Long,
    )
}
