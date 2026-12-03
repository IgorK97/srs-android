package com.example.srs.data.db.entity.lookups

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// аннотация сущности
@Entity(tableName = "deck_types", indices = [Index(value = ["name"], unique = true)])
data class DeckTypeEntity(
    @PrimaryKey @ColumnInfo(name = "deck_type_id") val id: Int,
    val name: String,
)
