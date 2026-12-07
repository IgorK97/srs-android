package com.example.srs.domain.utils

import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

const val NO_ID = ""

@OptIn(ExperimentalUuidApi::class)
fun newId(): String = Uuid.generateV7().toString()

enum class DeckType { REGULAR, LANGUAGE }

enum class StudyMode { PLAIN, TRANSCRIPTION }

enum class NoteState { NEW, LEARNING, REPETITION, RELEARNING }

enum class Rating { AGAIN, HARD, GOOD, EASY }

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class CardState { NEW, LEARNING, REPETITION, RELEARNING }
