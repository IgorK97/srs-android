package com.example.srs.data.ipa

import android.content.Context
import android.util.Log
import com.example.srs.domain.contracts.speech.IpaGenerator
import com.example.srs.domain.ipa.IpaSymbols
import com.example.srs.domain.models.Lang
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class EspeakIpaGenerator(
    context: Context,
) : IpaGenerator {
    private val installer = EspeakDataInstaller(context.applicationContext)
    private val lock = Mutex()
    private var ready = false
    private var failed = false
    private var currentVoice: String? = null

    override suspend fun generate(
        text: String,
        lang: Lang,
    ): String {
        val word = text.trim()
        if (word.isEmpty()) return ""
        return withContext(Dispatchers.IO) {
            lock.withLock {
                if (!ensureReady()) return@withLock ""
                if (!selectVoice(lang.ipaVoice)) return@withLock ""
                val raw = EspeakNative.nativeTextToIpa(word.toByteArray(Charsets.UTF_8)).toString(Charsets.UTF_8)
                IpaSymbols.wrap(IpaSymbols.sanitize(raw))
            }
        }
    }

    private fun ensureReady(): Boolean {
        if (ready) return true
        if (failed) return false
        try {
            val parent = installer.ensureInstalled()
            val rate = EspeakNative.nativeInit(parent.absolutePath)
            if (rate <= 0) error("espeak_Initialize вернул $rate (проверьте содержимое ${parent.absolutePath}/espeak-ng-data)")
            ready = true
        } catch (t: Throwable) {
            Log.e(TAG, "espeak-ng недоступен, транскрипция отключена", t)
            failed = true
        }
        return ready
    }

    private fun selectVoice(voice: String): Boolean {
        if (currentVoice == voice) return true
        if (EspeakNative.nativeSetVoice(voice) != 0) {
            Log.w(TAG, "Голос $voice не найден, пробую запасной 'en'")
            if (EspeakNative.nativeSetVoice("en") != 0) return false
        }
        currentVoice = voice
        return true
    }

    companion object {
        private const val TAG = "EspeakIpa"
    }
}
