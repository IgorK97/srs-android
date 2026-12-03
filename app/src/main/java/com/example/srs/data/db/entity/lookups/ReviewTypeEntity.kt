package com.example.srs.data.db.entity.lookups

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "review_types", indices = [Index(value = ["name"], unique = true)])
data class ReviewTypeEntity(
    @PrimaryKey @ColumnInfo(name = "review_type_id") val id: Int,
    val name: String,
)
