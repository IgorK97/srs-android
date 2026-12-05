package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Query
import com.example.srs.data.db.entity.core.CollectionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collection WHERE id = 1")
    suspend fun get(): CollectionEntity?

    @Query("SELECT * FROM collection WHERE id = 1")
    fun observe(): Flow<CollectionEntity?>

    @Query("UPDATE collection SET last_sync_at = :at, modified = :at WHERE id = 1")
    suspend fun markSynced(at: Long)
}
