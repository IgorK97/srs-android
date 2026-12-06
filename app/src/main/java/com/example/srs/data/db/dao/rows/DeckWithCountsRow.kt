package com.example.srs.data.db.dao.rows

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.example.srs.data.db.entity.core.DeckEntity

data class DeckWithCountsRow(
    @Embedded val deck: DeckEntity,
    @ColumnInfo(name = "new_total") val newTotal: Int,
    @ColumnInfo(name = "learning_due") val learningDue: Int,
    @ColumnInfo(name = "review_due") val reviewDue: Int,
    @ColumnInfo(name = "new_done") val newDone: Int,
    @ColumnInfo(name = "reviews_done") val reviewsDone: Int,
)
