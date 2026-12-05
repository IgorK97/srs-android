@file:Suppress("ktlint:standard:no-wildcard-imports")

package com.example.srs.data

import com.example.srs.domain.*
import com.example.srs.domain.contracts.repos.CardRepository
import com.example.srs.domain.contracts.repos.DeckRepository
import com.example.srs.domain.contracts.repos.NoteRepository
import com.example.srs.domain.models.Lang
import com.example.srs.domain.models.Note
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.CardState
import com.example.srs.domain.utils.DeckType
import com.example.srs.domain.utils.NoteState
import kotlinx.coroutines.flow.first

object Languages {
    val all =
        listOf(
            Lang("en-US", "English (US)", "по-английски"),
            Lang("en-GB", "English (UK)", "по-английски"),
            Lang("de-DE", "Deutsch", "по-немецки"),
            Lang("fr-FR", "Français", "по-французски"),
            Lang("es-ES", "Español", "по-испански"),
        )

    fun byTag(tag: String): Lang? = all.firstOrNull { it.tag == tag }
}

/**
 * Демо-данные из макетов. Заполняются через обычные репозитории (а не прямым SQL),
 * поэтому заодно проверяют, что весь стек «репозиторий → DAO → SQLite» работает.
 * Вызывается из AppContainer только в отладочной сборке и только один раз.
 */
object DemoData {
    private const val DAY = StudyQueue.DAY

    suspend fun insert(
        decks: DeckRepository,
        notes: NoteRepository,
        cards: CardRepository,
    ) {
        val en = Languages.byTag("en-US")
        val psychology = decks.createDeck("Psychology", DeckType.REGULAR, null)
        val english = decks.createDeck("English", DeckType.LANGUAGE, en)
        val history = decks.createDeck("History", DeckType.REGULAR, null)
        decks.createDeck("Essential words", DeckType.LANGUAGE, en)

        val now = System.currentTimeMillis()
        var order = 0L // разные createdAt, чтобы порядок «новых» карточек был предсказуем

        suspend fun n(
            deck: String,
            front: String,
            back: String,
            state: CardState,
            due: Long?,
            ipa: String = "",
        ) {
            val noteId =
                notes.create(
                    Note(deckId = back, front = front, back = back, ipa = ipa, createdAt = now + order++),
                )
            if (state != CardState.NEW) {
                val forward =
                    notes
                        .observeNotes(deck)
                        .first()
                        .first { it.id == noteId }
                        .cards
                        .first { it.ordinal == 0 }
                cards.setSchedule(forward.id, state, due?.let { now + it }, lastReviewedAt = now - DAY)
            }
        }

        val r = CardState.REPETITION
        val l = CardState.LEARNING
        val nw = CardState.NEW
        n(english, "A bit gloomy", "Жутковатый", r, 6 * DAY)
        n(english, "A few", "Несколько", l, 0)
        n(english, "Absence", "Отсутствие", r, 48 * DAY)
        n(english, "Abide", "Соблюсти", r, -2 * DAY)
        n(english, "All fired up", "Полный энтузиазма", nw, null)
        n(english, "Along", "Вместе", l, 2 * DAY)
        n(english, "Ambience", "Атмосфера", r, 21 * DAY)
        n(english, "Avail", "Польза", r, 4 * DAY)
        n(english, "Bark", "Кора", r, 4 * DAY)
        n(english, "Beak", "Клюв", r, 4 * DAY)
        n(english, "Bone-deep", "До самых костей", r, 4 * DAY)
        n(english, "Boreal", "Северный", r, 4 * DAY)
        n(english, "Bustling", "Оживлённый", r, 4 * DAY)
        n(english, "Calamity", "Бедствие", r, 4 * DAY)
        n(english, "Undergo", "Подвергаться", nw, null, "/ˌʌndəˈɡoʊ/")
        n(english, "Twist", "Закручиваться, скручиваться", nw, null, "/twɪst/")
        n(psychology, "Серотонин", "Нейромедиатор, стабилизирует настроение, отвечает за социальную уверенность и спокойствие.", nw, null)
        n(psychology, "Миндалевидное тело", "Роль миндалевидного тела (амигдалы) в лимбической системе", nw, null)
        n(history, "988", "Год крещения Руси", nw, null)
        n(history, "1380", "Год Куликовской битвы", l, 0)
    }
}
