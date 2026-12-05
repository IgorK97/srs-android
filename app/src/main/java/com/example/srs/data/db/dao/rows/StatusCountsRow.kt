package com.example.srs.data.db.dao.rows

import androidx.room.ColumnInfo

data class StatusCountsRow(
    @ColumnInfo(name = "new_count") val newCount: Int,
    val young: Int,
    val mature: Int,
    val learning: Int,
)
