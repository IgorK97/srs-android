package com.example.srs.data.db.entity.lookups

/*
 * Идентификаторы строк справочников. Должны совпадать с assets/db/seed_v1.sql.
 * Проверяется тестом DatabaseSmokeTest.
 */

object DeckTypeIds {
    const val REGULAR = 1
    const val LANGUAGE = 2
}

object NoteTypeIds {
    const val BASIC = 1
    const val LANGUAGE = 2
}

object StatusIds {
    const val NEW = 1
    const val LEARNING = 2
    const val REVIEW = 3
    const val RELEARNING = 4
}

object QueueIds {
    const val NEW = 1
    const val LEARNING = 2
    const val REVIEW = 3
    const val DAY_LEARNING = 4
    const val SUSPENDED = 5
    const val BURIED = 6
}

object ReviewTypeIds {
    const val LEARN = 1
    const val REVIEW = 2
    const val RELEARN = 3
    const val MANUAL = 4
}

object AnswerTypeIds {
    const val AGAIN = 1
    const val HARD = 2
    const val GOOD = 3
    const val EASY = 4
}

object BlobStateIds {
    const val LOCAL = 1
    const val SYNCED = 2
    const val REMOTE_ONLY = 3
}

object EntityTypeIds {
    const val NOTE = 1
    const val CARD = 2
    const val DECK = 3
    const val TAG = 4
    const val MEDIA = 5
}

/** USN (update sequence number): -1 = «изменено локально, ещё не синхронизировано». */
object Usn {
    const val PENDING: Long = -1
}

/** Поле Note.fields хранит значения полей через этот разделитель (U+001F, как в Anki). */
const val FIELD_SEPARATOR = '\u001F'

/** SQLite до 3.32 ограничивает число параметров «?» значением 999 — длинные IN (...) режем на части. */
const val SQL_CHUNK = 500
