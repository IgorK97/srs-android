cmake_minimum_required(VERSION 3.22.1)
project(espeakbridge LANGUAGES CXX)

#   cpp/espeak-ng/include/espeak-ng/speak_lib.h
#   cpp/espeak-ng/lib/<ABI>/libespeak-ng.a
set(ESPEAK_DIR ${CMAKE_CURRENT_SOURCE_DIR}/espeak-ng)

add_library(espeak-ng STATIC IMPORTED)
set_target_properties(espeak-ng PROPERTIES
        IMPORTED_LOCATION ${ESPEAK_DIR}/lib/${ANDROID_ABI}/libespeak-ng.a)

add_library(espeakbridge SHARED espeak_bridge.cpp)
target_include_directories(espeakbridge PRIVATE ${ESPEAK_DIR}/include)
target_link_libraries(espeakbridge espeak-ng log m)

add_library(ucd STATIC IMPORTED)
set_target_properties(ucd PROPERTIES
        IMPORTED_LOCATION ${ESPEAK_DIR}/lib/${ANDROID_ABI}/libucd.a)
target_link_libraries(espeakbridge ucd)