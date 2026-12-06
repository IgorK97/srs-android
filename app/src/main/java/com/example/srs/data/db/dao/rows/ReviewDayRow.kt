package com.example.srs.data.db.dao.rows

import androidx.room.ColumnInfo

data class ReviewDayRow(
    @ColumnInfo(name = "review_date") val reviewDate: Long,
    @ColumnInfo(name = "review_type_id") val reviewTypeId: Int,
)
