package com.example.srs.data.db.entity.lookups.constants

/** Поле Note.fields хранит значения полей через этот разделитель (U+001F, как в Anki). */
const val FIELD_SEPARATOR = '\u001F'

/** SQLite до 3.32 ограничивает число параметров «?» значением 999 — длинные IN (...) режем на части. */
const val SQL_CHUNK = 500
