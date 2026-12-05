package com.example.srs.data.db.entity.lookups

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// object EntityTypeIds {
//    const val NOTE = 1
//    const val CARD = 2
//    const val DECK = 3
//    const val TAG = 4
//    const val MEDIA = 5
// }

@Entity(tableName = "entity_types", indices = [Index(value = ["name"], unique = true)])
data class EntityTypeEntity(
    @PrimaryKey @ColumnInfo(name = "entity_type_id") val id: Int,
    val name: String,
)
