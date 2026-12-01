package com.example.srs.data.db.entity.lookups

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "blob_states", indices = [Index(value = ["name"], unique = true)])
data class BlobStateEntity(
    @PrimaryKey @ColumnInfo(name = "blob_state_id") val id: Int,
    val name: String,
)
