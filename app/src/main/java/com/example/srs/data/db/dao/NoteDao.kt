package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.example.srs.data.db.dao.rows.NoteRow
import com.example.srs.data.db.entity.core.CardEntity
import com.example.srs.data.db.entity.core.NoteEntity
import com.example.srs.data.db.entity.lookups.SQL_CHUNK
import com.example.srs.data.db.entity.lookups.StatusIds
import com.example.srs.data.db.entity.lookups.Usn
import kotlinx.coroutines.flow.Flow

private const val NOTE_ROW_SELECT =
    "SELECT n.note_id AS note_id, n.deck_id AS deck_id, n.note_type_id AS note_type_id, " +
        "n.fields AS fields, n.created AS created, c.card_id AS card_id, " +
        "c.status_id AS status_id, c.due AS due, c.scheduler_data AS scheduler_data " +
        "FROM notes n JOIN cards c ON c.note_id = n.note_id AND c.ordinal = 0"

/**
 * DAO — абстрактный класс (а не interface), потому что в нём есть методы с @Transaction и телом.
 * Такие методы должны быть `open`.
 */
@Dao
abstract class NoteDao {
    // ---------------------------------------------------------------- чтение
    @Query("$NOTE_ROW_SELECT WHERE n.deck_id = :deckId ORDER BY n.created, n.note_id")
    abstract fun observeRows(deckId: ByteArray): Flow<List<NoteRow>>

    @Query("$NOTE_ROW_SELECT WHERE n.note_id = :noteId")
    abstract suspend fun getRow(noteId: ByteArray): NoteRow?

    /** Карточки, которые пора показать (не новые, срок наступил), самые просроченные первыми. */
    @Query(
        "$NOTE_ROW_SELECT WHERE n.deck_id = :deckId AND c.status_id != ${StatusIds.NEW} " +
            "AND COALESCE(c.due, 0) <= :cutoff ORDER BY c.due LIMIT :limit",
    )
    abstract suspend fun dueRows(
        deckId: ByteArray,
        cutoff: Long,
        limit: Int,
    ): List<NoteRow>

    @Query(
        "$NOTE_ROW_SELECT WHERE n.deck_id = :deckId AND c.status_id = ${StatusIds.NEW} " +
            "ORDER BY n.created, n.note_id LIMIT :limit",
    )
    abstract suspend fun newRows(
        deckId: ByteArray,
        limit: Int,
    ): List<NoteRow>

    // ------------------------------------------------------- создание / правка
    @Insert
    abstract suspend fun insertNote(note: NoteEntity)

    @Insert
    abstract suspend fun insertCard(card: CardEntity)

    /** Заметка и её карточка создаются атомарно: либо обе, либо ничего. */
    @Transaction
    open suspend fun insertWithCard(
        note: NoteEntity,
        card: CardEntity,
    ) {
        insertNote(note)
        insertCard(card)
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
        "UPDATE cards SET status_id = :statusId, queue_id = :queueId, due = :due, " +
            "scheduler_data = :schedulerData, modified = :now, usn = ${Usn.PENDING} " +
            "WHERE note_id = :noteId AND ordinal = 0",
    )
    abstract suspend fun updateCardSchedule(
        noteId: ByteArray,
        statusId: Int,
        queueId: Int,
        due: Long?,
        schedulerData: String?,
        now: Long,
    )

    @Transaction
    open suspend fun updateWithCard(
        noteId: ByteArray,
        noteTypeId: Int,
        deckId: ByteArray,
        fields: String,
        statusId: Int,
        queueId: Int,
        due: Long?,
        schedulerData: String?,
        now: Long,
    ) {
        updateNote(noteId, noteTypeId, deckId, fields, now)
        updateCardSchedule(noteId, statusId, queueId, due, schedulerData, now)
    }

    // ------------------------------------------------------- массовые операции
    @Query("DELETE FROM notes WHERE note_id IN (:ids)")
    abstract suspend fun deleteChunk(ids: List<ByteArray>)

    @Query(
        "UPDATE notes SET deck_id = :deckId, modified = :now, usn = ${Usn.PENDING} WHERE note_id IN (:ids)",
    )
    abstract suspend fun moveChunk(
        ids: List<ByteArray>,
        deckId: ByteArray,
        now: Long,
    )

    @Query(
        "UPDATE cards SET due = :now, modified = :now, usn = ${Usn.PENDING} " +
            "WHERE note_id IN (:ids) AND status_id != ${StatusIds.NEW}",
    )
    abstract suspend fun rescheduleChunk(
        ids: List<ByteArray>,
        now: Long,
    )

    @Transaction
    open suspend fun deleteAll(ids: Collection<ByteArray>) {
        ids.chunked(SQL_CHUNK).forEach { deleteChunk(it) }
    }

    @Transaction
    open suspend fun moveAll(
        ids: Collection<ByteArray>,
        deckId: ByteArray,
        now: Long,
    ) {
        ids.chunked(SQL_CHUNK).forEach { moveChunk(it, deckId, now) }
    }

    @Transaction
    open suspend fun rescheduleAll(
        ids: Collection<ByteArray>,
        now: Long,
    ) {
        ids.chunked(SQL_CHUNK).forEach { rescheduleChunk(it, now) }
    }
}
