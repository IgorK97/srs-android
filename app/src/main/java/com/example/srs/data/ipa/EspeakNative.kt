package com.example.srs.data.ipa

/**
 * Тонкая JNI-обёртка над libespeak-ng (см. src/main/cpp/espeak_bridge.cpp).
 * Не потокобезопасна: espeak-ng держит глобальное состояние, вызывайте только из EspeakIpaGenerator
 * (там все вызовы идут под одним Mutex).
 */
internal object EspeakNative {
    init {
        System.loadLibrary("espeakbridge")
    }

    /**
     * @param dataParentDir каталог, ВНУТРИ которого лежит папка `espeak-ng-data`.
     * @return частота дискретизации (> 0) при успехе, иначе отрицательное число.
     */
    external fun nativeInit(dataParentDir: String): Int

    /** @return 0 при успехе (EE_OK), иначе код ошибки espeak (например, 2 — голос не найден). */
    external fun nativeSetVoice(voiceName: String): Int

    /** Текст (UTF-8) → IPA (UTF-8). Все клаузы склеены через пробел. Пустой массив — нет результата. */
    external fun nativeTextToIpa(textUtf8: ByteArray): ByteArray

    external fun nativeTerminate()
}
