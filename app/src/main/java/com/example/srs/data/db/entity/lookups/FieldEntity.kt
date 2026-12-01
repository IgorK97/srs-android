package com.example.srs.data.db.entity.lookups

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey

@Entity(
    tableName = "fields",
    primaryKeys = ["note_type_id", "ordinal"],
    foreignKeys = [
        ForeignKey(
            entity = NoteTypeEntity::class,
            parentColumns = ["note_type_id"],
            childColumns = ["note_type_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class FieldEntity(
    @ColumnInfo(name = "note_type_id") val noteTypeId: Int,
    val ordinal: Int,
    val name: String,
)
