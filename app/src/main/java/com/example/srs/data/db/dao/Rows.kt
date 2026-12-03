package com.example.srs.data.db.dao

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.example.srs.data.db.entity.core.DeckEntity

/** Результаты JOIN-запросов: это не таблицы, а «плоские» строки выборки. */

data class DeckWithCountsRow(
    @Embedded val deck: DeckEntity,
    @ColumnInfo(name = "new_total") val newTotal: Int,
    @ColumnInfo(name = "learning_due") val learningDue: Int,
    @ColumnInfo(name = "review_due") val reviewDue: Int,
)

/** Заметка вместе с её основной карточкой (ordinal = 0). */
data class NoteRow(
    @ColumnInfo(name = "note_id") val noteId: ByteArray,
    @ColumnInfo(name = "deck_id") val deckId: ByteArray,
    @ColumnInfo(name = "note_type_id") val noteTypeId: Int,
    val fields: String,
    val created: Long,
    @ColumnInfo(name = "card_id") val cardId: ByteArray,
    @ColumnInfo(name = "status_id") val statusId: Int,
    val due: Long?,
    @ColumnInfo(name = "scheduler_data") val schedulerData: String?,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as NoteRow

        if (noteTypeId != other.noteTypeId) return false
        if (created != other.created) return false
        if (statusId != other.statusId) return false
        if (due != other.due) return false
        if (!noteId.contentEquals(other.noteId)) return false
        if (!deckId.contentEquals(other.deckId)) return false
        if (fields != other.fields) return false
        if (!cardId.contentEquals(other.cardId)) return false
        if (schedulerData != other.schedulerData) return false

        return true
    }

    override fun hashCode(): Int {
        var result = noteTypeId
        result = 31 * result + created.hashCode()
        result = 31 * result + statusId
        result = 31 * result + due.hashCode()
        result = 31 * result + noteId.contentHashCode()
        result = 31 * result + deckId.contentHashCode()
        result = 31 * result + fields.hashCode()
        result = 31 * result + cardId.contentHashCode()
        result = 31 * result + schedulerData.hashCode()
        return result
    }
}

data class StatusCountsRow(
    @ColumnInfo(name = "new_count") val newCount: Int,
    val young: Int,
    val mature: Int,
    val learning: Int,
)
