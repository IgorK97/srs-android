package com.example.srs.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.srs.data.db.entity.core.GraveEntity
import com.example.srs.data.db.entity.lookups.Usn

@Dao
interface GraveDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(grave: GraveEntity)

    @Query("SELECT * FROM graves WHERE usn = ${Usn.PENDING}")
    suspend fun pending(): List<GraveEntity>
}
