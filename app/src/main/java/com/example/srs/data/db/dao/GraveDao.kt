package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.srs.data.db.entity.core.GraveEntity
import com.example.srs.data.db.entity.lookups.constants.EntityTypeIds
import com.example.srs.data.db.entity.lookups.constants.Usn

@Dao
interface GraveDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(grave: GraveEntity)

    @Query("SELECT * FROM graves WHERE usn = ${Usn.PENDING}")
    suspend fun pending(): List<GraveEntity>

    @Query(
        "INSERT OR REPLACE INTO graves(entity_id, entity_type_id, usn) " +
            "SELECT card_id, ${EntityTypeIds.CARD}, ${Usn.PENDING} FROM cards WHERE note_id IN (:noteIds)",
    )
    suspend fun graveCardsOfNotes(noteIds: List<ByteArray>)

    @Query(
        "INSERT OR REPLACE INTO graves(entity_id, entity_type_id, usn) " +
            "SELECT note_id, ${EntityTypeIds.NOTE}, ${Usn.PENDING} FROM notes WHERE note_id IN (:noteIds)",
    )
    suspend fun graveNotes(noteIds: List<ByteArray>)

    @Query(
        "INSERT OR REPLACE INTO graves(entity_id, entity_type_id, usn) " +
            "SELECT c.card_id, ${EntityTypeIds.CARD}, ${Usn.PENDING} FROM cards c " +
            "JOIN notes n ON n.note_id = c.note_id WHERE n.deck_id = :deckId",
    )
    suspend fun graveCardsOfDeck(deckId: ByteArray)

    @Query(
        "INSERT OR REPLACE INTO graves(entity_id, entity_type_id, usn) " +
            "SELECT note_id, ${EntityTypeIds.NOTE}, ${Usn.PENDING} FROM notes WHERE deck_id = :deckId",
    )
    suspend fun graveNotesOfDeck(deckId: ByteArray)

    @Query(
        "INSERT OR REPLACE INTO graves(entity_id, entity_type_id, usn) VALUES (:deckId, ${EntityTypeIds.DECK}, ${Usn.PENDING})",
    )
    suspend fun graveDeck(deckId: ByteArray)
}
