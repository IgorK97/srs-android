package com.example.srs.data.db.entity.lookups

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "statuses", indices = [Index(value = ["name"], unique = true)])
data class StatusEntity(
    @PrimaryKey @ColumnInfo(name = "status_id") val id: Int,
    val name: String,
)
