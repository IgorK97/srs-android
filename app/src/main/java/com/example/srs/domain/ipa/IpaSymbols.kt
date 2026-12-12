package com.example.srs.domain.ipa

object IpaSymbols {
    private fun keys(items: List<String>) = items.map { IpaKey(it) }

    val vowels: List<IpaKey> =
        keys(
            listOf(
                "i",
                "ɪ",
                "e",
                "ɛ",
                "æ",
                "a",
                "ɑ",
                "ɒ",
                "ɔ",
                "o",
                "ʊ",
                "u",
                "ʌ",
                "ə",
                "ɜ",
                "ɚ",
                "ɝ",
                "ɐ",
                "ᵻ",
                "ɵ",
                "ɨ",
                "ʉ",
                "iː",
                "ɑː",
                "ɔː",
                "uː",
                "ɜː",
            ),
        )

    val diphthongs: List<IpaKey> =
        keys(
            listOf(
                "eɪ",
                "aɪ",
                "ɔɪ",
                "aʊ",
                "oʊ",
                "əʊ",
                "ɪə",
                "eə",
                "ɛə",
                "ʊə",
                "ɪɹ",
                "ɛɹ",
                "ɑːɹ",
                "ɔːɹ",
                "ʊɹ",
            ),
        )

    val consonants: List<IpaKey> =
        keys(
            listOf(
                "p",
                "b",
                "t",
                "d",
                "k",
                "ɡ",
                "tʃ",
                "dʒ",
                "f",
                "v",
                "θ",
                "ð",
                "s",
                "z",
                "ʃ",
                "ʒ",
                "h",
                "m",
                "n",
                "ŋ",
                "l",
                "ɹ",
                "j",
                "w",
                "r",
                "ɾ",
                "ʔ",
                "ɫ",
                "x",
                "ʍ",
            ),
        )

    val marks: List<IpaKey> =
        keys(listOf("ˈ", "ˌ", "ː", "ˑ"))

    fun keys(group: IpaGroup): List<IpaKey> =
        when (group) {
            IpaGroup.VOWELS -> vowels
            IpaGroup.DIPHTHONGS -> diphthongs
            IpaGroup.CONSONANTS -> consonants
            IpaGroup.MARKS -> marks
        }

    private val allowedChars: Set<Char> =
        (vowels + diphthongs + consonants + marks)
            .flatMap { it.label.toList() }
            .toSet() + ' ' + '/'

    fun isAllowed(ch: Char): Boolean = ch in allowedChars

    fun isValid(text: String): Boolean = text.all({ c -> isAllowed(c) })

    fun strip(stored: String): String = stored.trim().trim('/')

    fun wrap(inner: String): String = if (inner.isEmpty()) "" else "/$inner/"

    fun sanitize(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when {
                ch == '/' -> Unit
                ch.isWhitespace() -> if (sb.isNotEmpty() && sb.last() != ' ') sb.append(' ') else Unit
                isAllowed(ch) -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }
}
