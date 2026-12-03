@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.data

import android.content.Context
import android.speech.tts.TextToSpeech
import com.example.srs.domain.*
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * ЗАГЛУШКА алгоритма. Чтобы подключить FSRS: напишите класс FsrsScheduler : Scheduler
 * и подставьте его в AppContainer. Параметры алгоритма храните в Note.schedulerData.
 */
class StubScheduler : Scheduler {
    private val steps =
        mapOf(
            Rating.AGAIN to StudyQueue.MINUTE,
            Rating.HARD to 5 * StudyQueue.MINUTE,
            Rating.GOOD to 10 * StudyQueue.MINUTE,
            Rating.EASY to 3 * StudyQueue.DAY,
        )

    override fun previewIntervals(
        note: Note,
        deck: Deck,
    ): Map<Rating, Long> = steps

    override fun schedule(
        note: Note,
        rating: Rating,
        deck: Deck,
        now: Long,
    ): ScheduleResult {
        val interval = steps.getValue(rating)
        return ScheduleResult(
            state = if (rating == Rating.EASY) NoteState.REVIEW else NoteState.LEARNING,
            dueAt = now + interval,
            intervalMillis = interval,
        )
    }
}

class StaticLanguageProvider : LanguageProvider {
    override val languages: List<Lang> = Languages.all
}

/** ЗАГЛУШКА транскрипции: словарь на несколько слов. */
class FakeIpaGenerator : IpaGenerator {
    private val dict =
        mapOf(
            "contender" to "/kənˈtendər/",
            "undergo" to "/ˌʌndəˈɡoʊ/",
            "twist" to "/twɪst/",
            "avail" to "/əˈveɪl/",
        )

    override suspend fun generate(
        text: String,
        lang: Lang,
    ): String {
        delay(150)
        return dict[text.trim().lowercase()] ?: "/${text.trim().lowercase()}/"
    }
}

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

/** Озвучка системным TextToSpeech (работает по-настоящему). */
class AndroidSpeechPlayer(
    context: Context,
) : SpeechPlayer {
    private var ready = false
    private val tts =
        TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
        }

    override fun speak(
        text: String,
        lang: Lang?,
    ) {
        if (!ready || text.isBlank()) return
        if (lang != null) tts.language = Locale.forLanguageTag(lang.tag)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "srs-utterance")
    }
}
