package com.example.srs.data.db.entity.lookups

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "queues", indices = [Index(value = ["name"], unique = true)])
data class QueueEntity(
    @PrimaryKey @ColumnInfo(name = "queue_id") val id: Int,
    val name: String,
)
