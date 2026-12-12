package com.example.srs.data.db.dao.rows

import androidx.room.ColumnInfo
import androidx.room.Embedded

/** Карточка с данными заметки плюс число карточек в этой заметке */
data class CardListRow(
    @Embedded val card: CardRow,
    @ColumnInfo(name = "cards_in_note") val cardsInNote: Int,
)

/** Сколько всего заметок и карточек в колоде */
data class DeckTotalsRow(
    @ColumnInfo(name = "note_count") val notes: Int,
    @ColumnInfo(name = "card_count") val cards: Int,
)
