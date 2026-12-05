package com.example.srs.domain.contracts.speech

import com.example.srs.domain.models.Lang

/** Генерация транскрипции. Сейчас — заглушка. */
interface IpaGenerator {
    suspend fun generate(
        text: String,
        lang: Lang,
    ): String
}
