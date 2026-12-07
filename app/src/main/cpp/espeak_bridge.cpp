// Минимальный JNI-мост к libespeak-ng: инициализация, выбор голоса, текст -> IPA.
// Kotlin-сторона: com.example.srs.data.ipa.EspeakNative.
#include <jni.h>
#include <android/log.h>

#include <string>

#include <espeak-ng/speak_lib.h>

#define LOG_TAG "EspeakBridge"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)

namespace {
// Значения из speak_lib.h (продублированы, чтобы не зависеть от имён макросов в разных версиях).
    constexpr int kCharsUtf8 = 1;      // espeakCHARS_UTF8
    constexpr int kPhonemesIpa = 0x02; // phoneme_mode: bit 1 = IPA вместо ASCII-имён фонем
    constexpr int kMaxClauses = 1024;  // защита от бесконечного цикла
}  // namespace

extern "C" {

JNIEXPORT jint JNICALL
Java_com_example_srs_data_ipa_EspeakNative_nativeInit(JNIEnv *env, jobject /*thiz*/, jstring dataParentDir) {
    const char *path = env->GetStringUTFChars(dataParentDir, nullptr);
    // path — каталог, внутри которого лежит espeak-ng-data.
    // AUDIO_OUTPUT_SYNCHRONOUS: звук не нужен, только фонемы.
    // espeakINITIALIZE_DONT_EXIT: при ошибке вернуть код, а не вызвать exit() и убить приложение.
    int rate = espeak_Initialize(AUDIO_OUTPUT_SYNCHRONOUS, 0, path, espeakINITIALIZE_DONT_EXIT);
    if (rate < 0) LOGE("espeak_Initialize failed (path=%s)", path);
    env->ReleaseStringUTFChars(dataParentDir, path);
    return rate;
}

JNIEXPORT jint JNICALL
Java_com_example_srs_data_ipa_EspeakNative_nativeSetVoice(JNIEnv *env, jobject /*thiz*/, jstring voiceName) {
    const char *name = env->GetStringUTFChars(voiceName, nullptr);
    int result = static_cast<int>(espeak_SetVoiceByName(name));
    env->ReleaseStringUTFChars(voiceName, name);
    return result;
}

JNIEXPORT jbyteArray JNICALL
Java_com_example_srs_data_ipa_EspeakNative_nativeTextToIpa(JNIEnv *env, jobject /*thiz*/, jbyteArray textUtf8) {
    // Берём байты UTF-8 напрямую: GetStringUTFChars отдаёт «modified UTF-8», что для эмодзи/нуль-символа неверно.
    const jsize len = env->GetArrayLength(textUtf8);
    std::string input(static_cast<size_t>(len), '\0');
    env->GetByteArrayRegion(textUtf8, 0, len, reinterpret_cast<jbyte *>(&input[0]));

    // espeak_TextToPhonemes обрабатывает ОДНУ клаузу за вызов и сдвигает указатель;
    // по окончании текста указатель становится NULL.
    const void *cursor = input.c_str();
    std::string output;
    for (int i = 0; cursor != nullptr && i < kMaxClauses; ++i) {
        const char *phonemes = espeak_TextToPhonemes(&cursor, kCharsUtf8, kPhonemesIpa);
        if (phonemes == nullptr) break;
        if (*phonemes != '\0') {
            if (!output.empty()) output += ' ';
            output += phonemes;
        }
    }

    jbyteArray result = env->NewByteArray(static_cast<jsize>(output.size()));
    if (result != nullptr && !output.empty()) {
        env->SetByteArrayRegion(result, 0, static_cast<jsize>(output.size()),
                                reinterpret_cast<const jbyte *>(output.data()));
    }
    return result;
}

JNIEXPORT void JNICALL
Java_com_example_srs_data_ipa_EspeakNative_nativeTerminate(JNIEnv * /*env*/, jobject /*thiz*/) {
espeak_Terminate();
}

}  // extern "C"
