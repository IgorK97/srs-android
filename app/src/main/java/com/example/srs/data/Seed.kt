package com.example.srs.data

import com.example.srs.domain.*

object Languages {
    val all = listOf(
        Lang("en-US", "English (US)", "по-английски"),
        Lang("en-GB", "English (UK)", "по-английски"),
        Lang("de-DE", "Deutsch", "по-немецки"),
        Lang("fr-FR", "Français", "по-французски"),
        Lang("es-ES", "Español", "по-испански"),
    )

    fun byTag(tag: String): Lang? = all.firstOrNull { it.tag == tag }
}

/** Демо-данные из макетов. Используются при первом запуске. */
object Seed {
    private const val DAY = StudyQueue.DAY

    fun decks(): List<Deck> {
        val en = Languages.byTag("en-US")
        return listOf(
            Deck(id = 1, name = "Psychology"),
            Deck(id = 2, name = "English", type = DeckType.LANGUAGE, language = en),
            Deck(id = 3, name = "History"),
            Deck(id = 4, name = "Essential words", type = DeckType.LANGUAGE, language = en),
        )
    }

    fun notes(): List<Note> {
        val now = System.currentTimeMillis()
        var id = 1L
        fun n(deck: Long, front: String, back: String, state: NoteState, due: Long?, ipa: String = "") =
            Note(id = id++, deckId = deck, front = front, back = back, ipa = ipa, state = state,
                dueAt = due?.let { now + it })

        val r = NoteState.REVIEW
        val l = NoteState.LEARNING
        val nw = NoteState.NEW
        return listOf(
            n(2, "A bit gloomy", "Жутковатый", r, 6 * DAY),
            n(2, "A few", "Несколько", l, 0),
            n(2, "Absence", "Отсутствие", r, 48 * DAY),
            n(2, "Abide", "Соблюсти", r, -2 * DAY),
            n(2, "All fired up", "Полный энтузиазма", nw, null),
            n(2, "Along", "Вместе", l, 2 * DAY),
            n(2, "Ambience", "Атмосфера", r, 21 * DAY),
            n(2, "Avail", "Польза", r, 4 * DAY),
            n(2, "Bark", "Кора", r, 4 * DAY),
            n(2, "Beak", "Клюв", r, 4 * DAY),
            n(2, "Bone-deep", "До самых костей", r, 4 * DAY),
            n(2, "Boreal", "Северный", r, 4 * DAY),
            n(2, "Bustling", "Оживлённый", r, 4 * DAY),
            n(2, "Calamity", "Бедствие", r, 4 * DAY),
            n(2, "Undergo", "Подвергаться", nw, null, "/ˌʌndəˈɡoʊ/"),
            n(2, "Twist", "Закручиваться, скручиваться", nw, null, "/twɪst/"),
            n(1, "Серотонин", "Нейромедиатор, стабилизирует настроение, отвечает за социальную уверенность и спокойствие.", nw, null),
            n(1, "Миндалевидное тело", "Роль миндалевидного тела (амигдалы) в лимбической системе", nw, null),
            n(3, "988", "Год крещения Руси", nw, null),
            n(3, "1380", "Год Куликовской битвы", l, 0),
        )
    }
}
