package com.example.srs.ui.navigation

import com.example.srs.domain.NO_ID

fun ByteArray.toRouteId(): String = joinToString("") { "%02x".format(it) }

fun String?.toIdBytes(): ByteArray =
    if (isNullOrEmpty()) {
        NO_ID
    } else {
        ByteArray(length / 2) { substring(it * 2, it * 2 + 2).toInt(16).toByte() }
    }
