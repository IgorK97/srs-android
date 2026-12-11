package com.example.srs.data.ipa

import android.content.Context
import android.util.Log
import com.example.srs.domain.contracts.speech.IpaGenerator
import com.example.srs.domain.ipa.IpaSymbols
import com.example.srs.domain.models.Lang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class EspeakIpaGenerator(
    context: Context,
) : IpaGenerator {
    private val installer = EspeakDataInstaller(context.applicationContext)
    private var ready = false
    private var failed = false
    private var currentLangVoice: String? = null

    override suspend fun generate(
        text: String,
        lang: Lang,
    ): String {
        val word = text.trim()
        if (word.isEmpty()) return ""
        return withContext(Dispatchers.IO) {
            if (!ensureReady()) return@withContext "" // нелокальный ретерн здесь запрещен, тк не встраиваемая функция, нужно дать метку
            if (!selectVoice(lang.ipaVoice)) return@withContext ""
            val raw = EspeakNative.nativeTextToIpa(word.toByteArray()).toString(Charsets.UTF_8)
            IpaSymbols.wrap(IpaSymbols.sanitize(raw))
        }
    }

    private fun ensureReady(): Boolean {
        if (ready) return true
        if (failed) return false
        try {
            val parent = installer.ensureInstalled()
            val rate = EspeakNative.nativeInit(parent.absolutePath)
            if (rate <= 0) error("Ошибка, espeak_Initialize вернул $rate")
            ready = true
        } catch (t: Throwable) {
            Log.e("EspeakIpa", "espeak-ng недоступен, транскрипция отключена", t)
            failed = true
        }
        return ready
    }

    private fun selectVoice(voice: String): Boolean {
        if (currentLangVoice == voice) return true
        if (EspeakNative.nativeSetVoice(voice) != 0) {
            Log.w("EspeakIpa", "Голос $voice не найден")
            return false
        }
        currentLangVoice = voice
        return true
    }
}
