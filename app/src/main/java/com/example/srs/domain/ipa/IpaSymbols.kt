package com.example.srs.domain.ipa

/**
 * Всё, что нужно знать об IPA в приложении: какие символы допустимы, как хранится запись
 * (внутри косых черт: «/kənˈtendɚ/») и какие клавиши есть на клавиатуре.
 *
 * Набор клавиш — фонемы американского (General American) и британского (RP) английского,
 * плюс символы, которые реально выдаёт espeak-ng (ᵻ, ɐ, ɾ, ɚ ...), чтобы сгенерированную запись
 * можно было полностью отредактировать теми же клавишами.
 */
object IpaSymbols {
    private const val DOTTED_CIRCLE = "\u25CC"

    private fun keys(vararg items: String) = items.map { IpaKey(it) }

    private fun mark(codePoint: String) = IpaKey(label = DOTTED_CIRCLE + codePoint, insert = codePoint)

    val vowels: List<IpaKey> =
        keys(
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
        )

    val diphthongs: List<IpaKey> =
        keys(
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
        )

    val consonants: List<IpaKey> =
        keys(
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
        )

    val marks: List<IpaKey> =
        keys("ˈ", "ˌ", "ː", "ˑ", ".", "‿", "(", ")", "ʰ", "ʷ", "ʲ") +
            listOf(mark("\u0361"), mark("\u0329"), mark("\u032F"), mark("\u0303"), mark("\u0325"))

    fun keys(group: IpaGroup): List<IpaKey> =
        when (group) {
            IpaGroup.VOWELS -> vowels
            IpaGroup.DIPHTHONGS -> diphthongs
            IpaGroup.CONSONANTS -> consonants
            IpaGroup.MARKS -> marks
        }

    fun isAllowed(ch: Char): Boolean =
        when (ch) {
            in 'a'..'z', ' ', '.', '/', '(', ')', '|' -> true

            '\u00E6', '\u00E7', '\u00F0', '\u00F8', '\u0153', '\u014B' -> true

            // æ ç ð ø œ ŋ
            '\u03B2', '\u03B8', '\u03C7' -> true

            // β θ χ
            in '\u0250'..'\u02FF' -> true

            // расширения IPA и модифицирующие буквы (ɐ ɹ ʃ ˈ ˌ ː ʰ ...)
            in '\u0300'..'\u036F' -> true

            // комбинирующие знаки (\u25CC\u0329 \u25CC\u0361 \u25CC\u0303 ...)
            in '\u1D00'..'\u1DBF' -> true

            // фонетические расширения (ᵻ ᵊ ...)
            '\u2016', '\u203F', '\u2197', '\u2198' -> true

            // ‖ ‿ ↗ ↘
            else -> false
        }

    fun isValid(text: String): Boolean = text.all(::isAllowed)

    fun strip(stored: String): String = stored.trim().trim('/')

    fun wrap(inner: String): String = if (inner.isEmpty()) "" else "/$inner"

    fun sanitize(text: String): String {
        val sb = StringBuilder(text.length)
        for (ch in text) {
            when {
                ch == '/' -> Unit
                ch == 'g' -> sb.append('\u0261')
                ch.isWhitespace() -> if (sb.isNotEmpty() && sb.last() != ' ') sb.append(' ')
                isAllowed(ch) -> sb.append(ch)
            }
        }
        return sb.toString().trim()
    }
}
