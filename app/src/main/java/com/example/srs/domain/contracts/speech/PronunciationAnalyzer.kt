package com.example.srs.domain.contracts.speech

import com.example.srs.domain.models.Lang
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.PronunciationResult

/** Анализ произношения (MDD). Сейчас — заглушка. */
interface PronunciationAnalyzer {
    suspend fun analyze(
        note: Note,
        lang: Lang?,
    ): PronunciationResult
}
