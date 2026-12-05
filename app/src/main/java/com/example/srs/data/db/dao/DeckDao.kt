package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.srs.data.db.dao.rows.DeckWithCountsRow
import com.example.srs.data.db.entity.core.DeckEntity
import com.example.srs.data.db.entity.lookups.constants.StatusIds
import kotlinx.coroutines.flow.Flow

@Dao
interface DeckDao {
    @Insert
    suspend fun insert(deck: DeckEntity)

    @Query("SELECT * FROM decks WHERE deck_id = :id")
    suspend fun get(id: ByteArray): DeckEntity?

    @Query("SELECT * FROM decks WHERE deck_id = :id")
    fun observe(id: ByteArray): Flow<DeckEntity?>

    @Query("SELECT COUNT(*) FROM decks")
    suspend fun count(): Int

    @Query(
        "UPDATE decks SET deck_name = :name, deck_type_id = :typeId, configuration = :config, " +
            "modified = :now, usn = :usn WHERE deck_id = :id",
    )
    suspend fun update(
        id: ByteArray,
        name: String,
        typeId: Int,
        config: String,
        now: Long,
        usn: Long,
    )

    /** Каскадно удаляет заметки и карточки колоды (ON DELETE CASCADE). */
    @Query("DELETE FROM decks WHERE deck_id = :id")
    suspend fun delete(id: ByteArray)

    /**
     * Колоды со счётчиками «к показу»: один запрос вместо загрузки всех карточек.
     * Flow сам переиздаётся, когда меняются таблицы decks / notes / cards.
     */
    @Query(
        "SELECT d.*, " +
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.NEW} THEN 1 ELSE 0 END), 0) AS new_total, " +
            "COALESCE(SUM(CASE WHEN c.status_id IN (${StatusIds.LEARNING}, ${StatusIds.RELEARNING}) " +
            "AND COALESCE(c.due, 0) <= :cutoff THEN 1 ELSE 0 END), 0) AS learning_due, " +
            "COALESCE(SUM(CASE WHEN c.status_id = ${StatusIds.REVIEW} " +
            "AND COALESCE(c.due, 0) <= :cutoff THEN 1 ELSE 0 END), 0) AS review_due " +
            "FROM decks d " +
            "LEFT JOIN notes n ON n.deck_id = d.deck_id " +
            "LEFT JOIN cards c ON c.note_id = n.note_id " +
            "GROUP BY d.deck_id " +
            "ORDER BY d.created, d.deck_name",
    )
    fun observeWithCounts(cutoff: Long): Flow<List<DeckWithCountsRow>>
}
