cmake_minimum_required(VERSION 3.22.1)
project(espeakbridge LANGUAGES CXX)

# Ожидаемая раскладка (положите свои сборки сюда, см. cpp/README.md):
#   cpp/espeak-ng/include/espeak-ng/speak_lib.h (+ espeak_ng.h, encoding.h)
#   cpp/espeak-ng/lib/<ABI>/libespeak-ng.a      (статическая сборка под каждый ABI)
#   cpp/espeak-ng/lib/<ABI>/libucd.a            (если ucd-tools собраны отдельно)
set(ESPEAK_DIR ${CMAKE_CURRENT_SOURCE_DIR}/espeak-ng)

add_library(espeak-ng STATIC IMPORTED)
set_target_properties(espeak-ng PROPERTIES
        IMPORTED_LOCATION ${ESPEAK_DIR}/lib/${ANDROID_ABI}/libespeak-ng.a)

add_library(espeakbridge SHARED espeak_bridge.cpp)
target_include_directories(espeakbridge PRIVATE ${ESPEAK_DIR}/include)
target_link_libraries(espeakbridge espeak-ng log m)

if (EXISTS ${ESPEAK_DIR}/lib/${ANDROID_ABI}/libucd.a)
    add_library(ucd STATIC IMPORTED)
    set_target_properties(ucd PROPERTIES
            IMPORTED_LOCATION ${ESPEAK_DIR}/lib/${ANDROID_ABI}/libucd.a)
    target_link_libraries(espeakbridge ucd)
endif ()

# Google Play требует поддержки страниц 16 КБ (targetSdk 35). NDK r28+ делает это сам, для старых NDK — флаг.
target_link_options(espeakbridge PRIVATE -Wl,-z,max-page-size=16384)
