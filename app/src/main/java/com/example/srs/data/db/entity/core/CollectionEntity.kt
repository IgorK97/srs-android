package com.example.srs.data.db.entity.core

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/** Единственная строка (id = 1) с метаданными коллекции. */
@Entity(tableName = "collection")
data class CollectionEntity(
    @PrimaryKey val id: Int,
    val usn: Long,
    val created: Long,
    val modified: Long,
    @ColumnInfo(name = "schema_changed") val schemaChanged: Long,
    @ColumnInfo(name = "last_sync_at") val lastSyncAt: Long?,
    @ColumnInfo(name = "schema_version") val schemaVersion: Int,
    val configuration: String,
)
