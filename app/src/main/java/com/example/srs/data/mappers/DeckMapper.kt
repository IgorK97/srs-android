package com.example.srs.data.mappers

import com.example.srs.data.common.Languages
import com.example.srs.data.db.entity.core.DeckEntity
import com.example.srs.data.db.entity.lookups.constants.DeckTypeIds
import com.example.srs.domain.models.Deck
import com.example.srs.domain.models.DeckConfiguration
import com.example.srs.domain.utils.DeckType
import com.example.srs.domain.utils.StudyMode
import org.json.JSONObject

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

    private fun parseStudyMode(raw: String): StudyMode =
        when (raw) {
            "TRANSCRIPTION", "LANGUAGE" -> StudyMode.TRANSCRIPTION
            else -> StudyMode.PLAIN
        }

    fun toDomain(e: DeckEntity): Deck {
        val cfg = runCatching { JSONObject(e.configuration) }.getOrDefault(JSONObject())
        val defaultDeckConfig = DeckConfiguration()
        return Deck(
            id = e.id.toDomainId(),
            name = e.name,
            type = if (e.deckTypeId == DeckTypeIds.LANGUAGE) DeckType.LANGUAGE else DeckType.REGULAR,
            language = if (cfg.isNull("lang")) null else Languages.byTag(cfg.getString("lang")),
            studyMode =
                runCatching { StudyMode.valueOf(cfg.optString("studyMode", "NORMAL")) }
                    .getOrDefault(StudyMode.PLAIN),
            configuration =
                DeckConfiguration(
                    ipaEnabled = cfg.optBoolean("ipaEnabled", defaultDeckConfig.ipaEnabled),
                    ttsEnabled = cfg.optBoolean("ttsEnabled", defaultDeckConfig.ttsEnabled),
                    autoSpeak = cfg.optBoolean("autoSpeak", defaultDeckConfig.autoSpeak),
                    newPerDay = cfg.optInt("newPerDay", defaultDeckConfig.newPerDay),
                    reviewsPerDay = cfg.optInt("reviewsPerDay", defaultDeckConfig.reviewsPerDay),
                    initialEase = cfg.optDouble("initialEase", defaultDeckConfig.initialEase),
                    minEase = cfg.optDouble("minEase", defaultDeckConfig.minEase),
                    maxEase = cfg.optDouble("maxEase", defaultDeckConfig.maxEase),
                    againDelta = cfg.optDouble("againDelta", defaultDeckConfig.againDelta),
                    hardDelta = cfg.optDouble("hardDelta", defaultDeckConfig.hardDelta),
                    easyDelta = cfg.optDouble("easyDelta", defaultDeckConfig.easyDelta),
                    minInterval = cfg.optLong("minInterval", defaultDeckConfig.minInterval),
                    maxInterval = cfg.optLong("maxInterval", defaultDeckConfig.maxInterval),
                    graduatingInterval = cfg.optLong("graduatingInterval", defaultDeckConfig.graduatingInterval),
                    easyInterval = cfg.optLong("easyInterval", defaultDeckConfig.easyInterval),
                    maxCountSteps = cfg.optLong("maxCountSteps", defaultDeckConfig.maxCountSteps),
                    learningSteps =
                        cfg.optLongList(
                            "learningSteps",
                            defaultDeckConfig.learningSteps,
                        ),
                ),
        )
    }
}
