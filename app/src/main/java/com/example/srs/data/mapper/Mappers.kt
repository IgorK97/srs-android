package com.example.srs.data.mapper

import com.example.srs.data.Languages
import com.example.srs.data.db.dao.rows.NoteRow
import com.example.srs.data.db.entity.core.DeckEntity
import com.example.srs.data.db.entity.lookups.constants.DeckTypeIds
import com.example.srs.data.db.entity.lookups.constants.FIELD_SEPARATOR
import com.example.srs.data.db.entity.lookups.constants.QueueIds
import com.example.srs.data.db.entity.lookups.constants.StatusIds
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckConfiguration
import com.example.srs.domain.models.Note
import com.example.srs.domain.utils.DeckType
import com.example.srs.domain.utils.NoteState
import com.example.srs.domain.utils.Rating
import com.example.srs.domain.utils.StudyMode
import org.json.JSONObject

/** Преобразование «строка БД ↔ доменная модель». Весь формат хранения знает только этот файл. */
internal object DeckMapper {
    fun typeId(type: DeckType): Int =
        when (type) {
            DeckType.REGULAR -> DeckTypeIds.REGULAR
            DeckType.LANGUAGE -> DeckTypeIds.LANGUAGE
        }

    /** Настройки колоды лежат в столбце configuration как json. Неизвестные ключи игнорируются. */
    fun configJson(d: Deck): String =
        JSONObject()
            .put("lang", d.language?.tag ?: JSONObject.NULL)
            .put("studyMode", d.studyMode.name)
            .put("ipaEnabled", d.configuration.ipaEnabled)
            .put("ttsEnabled", d.configuration.ttsEnabled)
            .put("autoSpeak", d.configuration.autoSpeak)
            .put("newPerDay", d.configuration.newPerDay)
            .put("reviewsPerDay", d.configuration.reviewsPerDay)
            .put("initialEase", d.configuration.initialEase)
            .put("minEase", d.configuration.minEase)
            .put("maxEase", d.configuration.maxEase)
            .put("againDelta", d.configuration.againDelta)
            .put("hardDelta", d.configuration.hardDelta)
            .put("easyDelta", d.configuration.easyDelta)
            .put("minInterval", d.configuration.minInterval)
            .put("maxInterval", d.configuration.maxInterval)
            .put("graduatingInterval", d.configuration.graduatingInterval)
            .put("easyInterval", d.configuration.easyInterval)
            .put("maxCountSteps", d.configuration.maxCountSteps)
            .put("learningSteps", d.configuration.learningSteps)
            .toString()

    fun toDomain(e: DeckEntity): Deck {
        val cfg = runCatching { JSONObject(e.configuration) }.getOrDefault(JSONObject())
        return Deck(
            id = e.id.toDomainId(),
            name = e.name,
            type = if (e.deckTypeId == DeckTypeIds.LANGUAGE) DeckType.LANGUAGE else DeckType.REGULAR,
            language = if (cfg.isNull("lang")) null else Languages.byTag(cfg.getString("lang")),
            studyMode =
                runCatching { StudyMode.valueOf(cfg.optString("studyMode", "NORMAL")) }
                    .getOrDefault(StudyMode.NORMAL),
            configuration =
                DeckConfiguration(
                    ipaEnabled = cfg.optBoolean("ipaEnabled", true),
                    ttsEnabled = cfg.optBoolean("ttsEnabled", true),
                    autoSpeak = cfg.optBoolean("autoSpeak", false),
                    newPerDay = cfg.optInt("newPerDay", 20),
                    reviewsPerDay = cfg.optInt("reviewsPerDay", 200),
                    initialEase = cfg.optDouble("initialEase", 2.5),
                    minEase = cfg.optDouble("minEase", 1.3),
                    maxEase = cfg.optDouble("maxEase", 2.5),
                    againDelta = cfg.optDouble("againDelta", -0.2),
                    hardDelta = cfg.optDouble("hardDelta", -0.15),
                    easyDelta = cfg.optDouble("easyDelta", 0.15),
                    minInterval = cfg.optLong("minInterval", 1),
                    maxInterval = cfg.optLong("maxInterval", 180),
                    graduatingInterval = cfg.optLong("graduatingInterval", 1),
                    easyInterval = cfg.optLong("easyInterval", 1),
                    maxCountSteps = cfg.optLong("maxCountSteps", 6),
                    learningSteps =
                        cfg.optLongList(
                            "learningSteps",
                            listOf(
                                15_000L,
                                30_000L,
                                60_000L,
                                120_000L,
                                300_000L,
                                600_000L,
                            ),
                        ),
                ),
        )
    }
}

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

    fun statusId(state: NoteState): Int =
        when (state) {
            NoteState.NEW -> StatusIds.NEW
            NoteState.LEARNING -> StatusIds.LEARNING
            NoteState.REPETITION -> StatusIds.REVIEW
            NoteState.RELEARNING -> StatusIds.LEARNING
        }

    fun queueId(state: NoteState): Int =
        when (state) {
            NoteState.NEW -> QueueIds.NEW
            NoteState.LEARNING -> QueueIds.LEARNING
            NoteState.REPETITION -> QueueIds.REVIEW
            NoteState.RELEARNING -> QueueIds.REVIEW
        }

    fun state(statusId: Int): NoteState =
        when (statusId) {
            StatusIds.NEW -> NoteState.NEW
            StatusIds.REVIEW -> NoteState.REPETITION
            else -> NoteState.LEARNING // LEARNING и RELEARNING
        }

    /** Rating.ordinal: AGAIN=0 … EASY=3  →  answer_type_id: 1 … 4. */
    fun answerTypeId(rating: Rating): Int = rating.ordinal + 1

    fun toDomain(r: NoteRow): Note {
        val f = r.fields.split(FIELD_SEPARATOR)
        return Note(
            id = r.noteId.toDomainId(),
            deckId = r.deckId.toDomainId(),
            front = f.getOrElse(0) { "" },
            back = f.getOrElse(1) { "" },
            ipa = f.getOrElse(2) { "" },
            state = state(r.statusId),
            dueAt = r.due,
            schedulerData = r.schedulerData,
            createdAt = r.created,
            totalReps = 0,
            lapses = 0,
        )
    }
}
