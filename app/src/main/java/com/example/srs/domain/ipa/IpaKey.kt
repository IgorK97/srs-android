package com.example.srs.domain.ipa

/**
 * Клавиша: [label] рисуется на кнопке, [insert] вставляется в текст.
 * Для комбинирующих знаков они различаются: на кнопке — «\u25CC» + знак, в текст — только знак.
 */
data class IpaKey(
    val label: String,
    val insert: String = label,
)
