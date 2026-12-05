package com.example.srs.data.fakes

import com.example.srs.domain.contracts.speech.PronunciationAnalyzer
import com.example.srs.domain.models.Lang
import com.example.srs.domain.models.Note
import com.example.srs.domain.models.PhonemeResult
import com.example.srs.domain.models.PronunciationResult
import com.example.srs.domain.utils.Rating
import kotlinx.coroutines.delay

/** ЗАГЛУШКА анализа произношения. Сюда подключается реальный модуль (MDD). */
class FakePronunciationAnalyzer : PronunciationAnalyzer {
    private var counter = 0

    override suspend fun analyze(
        note: Note,
        lang: Lang?,
    ): PronunciationResult {
        delay(1200)
        val symbols =
            note.ipa
                .trim('/')
                .filter { !it.isWhitespace() && it != 'ˈ' && it != 'ˌ' }
                .map { it.toString() }
                .ifEmpty { note.front.map { it.lowercaseChar().toString() } }
        val withError = counter++ % 2 == 0
        val phonemes =
            symbols.mapIndexed { i, s ->
                PhonemeResult(s, correct = !(withError && i == symbols.lastIndex))
            }
        return if (withError) {
            PronunciationResult(
                note.front,
                phonemes,
                "Заглушка: звук «${symbols.last()}» произнесён неточно.",
                true,
                Rating.HARD,
            )
        } else {
            PronunciationResult(
                note.front,
                phonemes,
                "Неточности в произношении не найдены",
                false,
                Rating.EASY,
            )
        }
    }
}
