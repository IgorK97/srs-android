package com.example.srs.data.db.dao

import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteQuery
import com.example.srs.data.db.dao.rows.CARD_ROW_SELECT
import com.example.srs.data.db.entity.lookups.constants.FIELD_SEPARATOR
import com.example.srs.data.db.entity.lookups.constants.StatusIds
import com.example.srs.domain.models.CardSort
import com.example.srs.domain.models.CardSortField
import com.example.srs.domain.models.NoteFilter

object CardListSql {
    fun build(
        deckId: ByteArray,
        filter: NoteFilter,
        sort: CardSort,
        until: Long,
    ): SupportSQLiteQuery {
        val where =
            when (filter) {
                NoteFilter.ALL -> ""
                NoteFilter.NEW -> "AND c.status_id = ${StatusIds.NEW}"
                NoteFilter.DUE -> "AND c.status_id != ${StatusIds.NEW} AND COALESCE(c.due, 0) <= $until"
            }
        val dir = if (sort.ascending) "ASC" else "DESC"
        val orderBy =
            when (sort.field) {
                CardSortField.TEXT -> "r.fields COLLATE LOCALIZED $dir"

                CardSortField.CREATED -> "r.created $dir"

                // новые и карточки без срока всегда в конце, независимо от направления
                CardSortField.DUE -> "(r.status_id = ${StatusIds.NEW} OR r.due IS NULL), r.due $dir"
            }
        val sql =
            "SELECT r.*, (SELECT COUNT(*) FROM cards x WHERE x.note_id = r.note_id) AS cards_in_note " +
                "FROM ($CARD_ROW_SELECT WHERE n.deck_id = ? $where) AS r " +
                "ORDER BY $orderBy, r.note_id, r.ordinal"
        return SimpleSQLiteQuery(sql, arrayOf(deckId))
    }
}
