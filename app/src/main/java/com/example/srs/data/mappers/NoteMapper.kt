package com.example.srs.data.mappers

import com.example.srs.data.db.dao.rows.CardRow
import com.example.srs.data.db.entity.core.NoteEntity
import com.example.srs.data.db.entity.lookups.constants.FIELD_SEPARATOR
import com.example.srs.data.db.entity.lookups.constants.NoteTypeIds
import com.example.srs.domain.models.Note

internal object NoteMapper {
    // Поля заметки: [0] Front, [1] Back, [2] IPA (только у типа «Language»).
    fun encodeFields(
        note: Note,
        withIpa: Boolean,
    ): String {
        val sep = FIELD_SEPARATOR.toString()
        val parts =
            buildList {
                add(note.front)
                add(note.back)
                if (withIpa) add(note.ipa)
            }
        return parts.joinToString(sep) { it.replace(sep, "") }
    }

    fun noteTypeId(isLanguageDeck: Boolean): Int = if (isLanguageDeck) NoteTypeIds.LANGUAGE else NoteTypeIds.BASIC

    fun toDomain(e: NoteEntity): Note = fromFields(e.id, e.deckId, e.fields, e.created)

    fun toDomain(r: CardRow): Note = fromFields(r.noteId, r.deckId, r.fields, r.created)

    private fun fromFields(
        noteId: ByteArray,
        deckId: ByteArray,
        fields: String,
        created: Long,
    ): Note {
        val f = fields.split(FIELD_SEPARATOR)
        return Note(
            id = noteId.toDomainId(),
            deckId = deckId.toDomainId(),
            front = f.getOrElse(0) { "" },
            back = f.getOrElse(1) { "" },
            ipa = f.getOrElse(2) { "" },
            createdAt = created,
        )
    }
}
