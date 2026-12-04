package com.example.srs.domain.models

/** Язык колоды. [spokenPrompt] — для подсказки «Скажите по-английски». */
data class Lang(
    val tag: String,
    val displayName: String,
    val spokenPrompt: String,
)
