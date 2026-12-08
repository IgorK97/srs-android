#include <jni.h>
#include <android/log.h>

#include <string>

#include <espeak-ng/speak_lib.h>

#define LOG_TAG "EspeakBridge"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, LOG_TAG, __VA_ARGS__)


constexpr int Utf8_mode = 1;
constexpr int Ipa_mode = 0x02;
constexpr int kMaxClauses = 1024;


extern "C" {

JNIEXPORT jint JNICALL
Java_com_example_srs_data_ipa_EspeakNative_nativeInit(JNIEnv *env, jobject thiz, jstring dataParentDir) {
    const char *path = env->GetStringUTFChars(dataParentDir, nullptr);
    int rate = espeak_Initialize(AUDIO_OUTPUT_SYNCHRONOUS, 0, path, espeakINITIALIZE_DONT_EXIT);
    if (rate < 0) LOGE("espeak_Initialize failed (path=%s)", path);
    env->ReleaseStringUTFChars(dataParentDir, path);
    return rate;
}

JNIEXPORT jint JNICALL
Java_com_example_srs_data_ipa_EspeakNative_nativeSetVoice(JNIEnv *env, jobject thiz, jstring voiceName) {
    const char *name = env->GetStringUTFChars(voiceName, nullptr);
    jint result = (jint)(espeak_SetVoiceByName(name));
    env->ReleaseStringUTFChars(voiceName, name);
    return result;
}

JNIEXPORT jbyteArray JNICALL
Java_com_example_srs_data_ipa_EspeakNative_nativeTextToIpa(JNIEnv *env, jobject thiz, jbyteArray textUtf8) {
    const jsize len = env->GetArrayLength(textUtf8);
    std::string input((size_t)(len), '\0');
    env->GetByteArrayRegion(textUtf8, 0, len, (jbyte *)(&input[0]));

    const void *cursor = input.c_str();
    std::string output;
    for (int i = 0; cursor != nullptr && i < kMaxClauses; ++i) {
        const char *phonemes = espeak_TextToPhonemes(&cursor, Utf8_mode, Ipa_mode);
        if (phonemes == nullptr) break;
        if (*phonemes != '\0') {
            if (!output.empty()) output += ' ';
            output += phonemes;
        }
    }

    jbyteArray result = env->NewByteArray((jsize)(output.size()));
    if (result != nullptr && !output.empty()) {
        env->SetByteArrayRegion(result, 0, (jsize)(output.size()),
                (jbyte *)(&output[0]));
    }
    return result;
}

JNIEXPORT void JNICALL
Java_com_example_srs_data_ipa_EspeakNative_nativeTerminate(JNIEnv * env, jobject thiz) {
espeak_Terminate();
}

}
