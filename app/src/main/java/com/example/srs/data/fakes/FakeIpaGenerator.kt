package com.example.srs.data.fakes

import com.example.srs.domain.contracts.speech.IpaGenerator
import com.example.srs.domain.models.Lang
import kotlinx.coroutines.delay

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
