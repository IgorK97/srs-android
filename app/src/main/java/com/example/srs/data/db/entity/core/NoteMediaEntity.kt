package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "notes_media",
    primaryKeys = ["note_id", "media_id"],
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["note_id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = MediaEntity::class,
            parentColumns = ["media_id"],
            childColumns = ["media_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("media_id")],
)
data class NoteMediaEntity(
    @ColumnInfo(name = "note_id") val noteId: ByteArray,
    @ColumnInfo(name = "media_id") val mediaId: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as NoteMediaEntity

        if (!noteId.contentEquals(other.noteId)) return false
        if (!mediaId.contentEquals(other.mediaId)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = noteId.contentHashCode()
        result = 31 * result + mediaId.contentHashCode()
        return result
    }
}
