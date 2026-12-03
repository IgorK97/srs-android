package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    tableName = "notes_tags",
    primaryKeys = ["note_id", "tag_id"],
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["note_id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = TagEntity::class,
            parentColumns = ["tag_id"],
            childColumns = ["tag_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("tag_id")],
)
data class NoteTagEntity(
    @ColumnInfo(name = "note_id") val noteId: ByteArray,
    @ColumnInfo(name = "tag_id") val tagId: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as NoteTagEntity

        if (!noteId.contentEquals(other.noteId)) return false
        if (!tagId.contentEquals(other.tagId)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = noteId.contentHashCode()
        result = 31 * result + tagId.contentHashCode()
        return result
    }
}
