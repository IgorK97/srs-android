package com.example.srs.domain.ipa

/** Группа клавиш на экранной IPA-клавиатуре. */
enum class IpaGroup(
    val title: String,
) {
    VOWELS("Гласные"),
    DIPHTHONGS("Дифтонги"),
    CONSONANTS("Согласные"),
    MARKS("Знаки"),
}
