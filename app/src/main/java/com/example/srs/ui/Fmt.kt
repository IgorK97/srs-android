package com.example.srs.ui

import com.example.srs.domain.models.Card
import com.example.srs.domain.models.Note
import com.example.srs.domain.services.StudyQueue
import com.example.srs.domain.utils.CardState
import com.example.srs.domain.utils.NoteState
import com.example.srs.domain.utils.Rating
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

/** Форматирование текстов для интерфейса. */
object Fmt {
    private val ru = Locale.forLanguageTag("ru")
    private val fullDateFormat = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", ru)
    private val shortDateFormat = DateTimeFormatter.ofPattern("d MMM", ru)

    /** Воскресенье, 6 декабря 2026*/
    fun fullDate(d: LocalDate): String = d.format(fullDateFormat).replaceFirstChar { it.uppercase(ru) }

    /** 6 дек. */
    fun shortDate(d: LocalDate): String = d.format(shortDateFormat)

    fun plural(
        n: Int,
        one: String,
        few: String,
        many: String,
    ): String {
        val m100 = n % 100
        val m10 = n % 10
        return when {
            m100 in 11..14 -> many
            m10 == 1 -> one
            m10 in 2..4 -> few
            else -> many
        }
    }

    fun ratingLabel(r: Rating): String =
        when (r) {
            Rating.AGAIN -> "Снова"
            Rating.HARD -> "Трудно"
            Rating.GOOD -> "Хорошо"
            Rating.EASY -> "Легко"
        }

    /** «< 5 мин.», «3 дня» */
    fun intervalLabel(ms: Long): String {
        val minutes = ms / StudyQueue.MINUTE
        return when {
            minutes < 60 -> {
                "< ${maxOf(minutes, 1)} мин."
            }

            minutes < 60 * 24 -> {
                "${minutes / 60} ч."
            }

            else -> {
                val d = (minutes / (60 * 24)).toInt()
                "$d ${plural(d, "день", "дня", "дней")}"
            }
        }
    }

    fun isOverdue(
        card: Card?,
        now: Long,
    ): Boolean {
        val due = card?.dueAt ?: return false
        return card.state != CardState.NEW && now - due >= StudyQueue.DAY
    }

    /** «через 6 дн.», «просрочено 2 дн.», «сегодня», «новая» */
    fun dueLabel(
        card: Card?,
        now: Long,
    ): String {
        val due = card?.dueAt
        if (card == null || card.state == CardState.NEW || due == null) return "новая"
        val delta = due - now
        val days = abs(delta) / StudyQueue.DAY
        return when {
            delta < 0 && days >= 1 -> "просрочено $days дн."
            delta < StudyQueue.DAY -> "сегодня"
            days < 14 -> "через $days дн."
            days < 30 -> "через ${days / 7} нед."
            else -> "через ${"%.1f".format(ru, days / 30.0).removeSuffix(",0")} мес."
        }
    }

    fun percent(
        part: Int,
        total: Int,
    ): String = "%.2f%%".format(ru, if (total == 0) 0.0 else part * 100.0 / total)
}
