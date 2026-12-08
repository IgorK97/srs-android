package com.example.srs.data.ipa

object EspeakNative {
    init {
        System.loadLibrary("espeakbridge")
    }

    external fun nativeInit(dataParentDir: String): Int

    /** 0 - все хорошо */
    external fun nativeSetVoice(voiceName: String): Int

    external fun nativeTextToIpa(textUtf8: ByteArray): ByteArray

    external fun nativeTerminate()
}
