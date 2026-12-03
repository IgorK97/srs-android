package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.srs.data.db.entity.lookups.NoteTypeEntity

@Entity(
    tableName = "notes",
    foreignKeys = [
        ForeignKey(
            entity = NoteTypeEntity::class,
            parentColumns = ["note_type_id"],
            childColumns = ["note_type_id"],
        ),
        ForeignKey(
            entity = DeckEntity::class,
            parentColumns = ["deck_id"],
            childColumns = ["deck_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("deck_id"), Index("note_type_id")],
)
data class NoteEntity(
    @PrimaryKey @ColumnInfo(name = "note_id") val id: ByteArray,
    @ColumnInfo(name = "note_type_id") val noteTypeId: Int,
    @ColumnInfo(name = "deck_id") val deckId: ByteArray,
    /** Значения полей, разделённые U+001F. */
    val fields: String,
    val created: Long,
    val modified: Long,
    val usn: Long,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as NoteEntity

        if (noteTypeId != other.noteTypeId) return false
        if (created != other.created) return false
        if (modified != other.modified) return false
        if (usn != other.usn) return false
        if (!id.contentEquals(other.id)) return false
        if (!deckId.contentEquals(other.deckId)) return false
        if (fields != other.fields) return false

        return true
    }

    override fun hashCode(): Int {
        var result = noteTypeId
        result = 31 * result + created.hashCode()
        result = 31 * result + modified.hashCode()
        result = 31 * result + usn.hashCode()
        result = 31 * result + id.contentHashCode()
        result = 31 * result + deckId.contentHashCode()
        result = 31 * result + fields.hashCode()
        return result
    }
}
