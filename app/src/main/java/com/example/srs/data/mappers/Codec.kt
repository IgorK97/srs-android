package com.example.srs.data.mappers

import org.json.JSONObject
import kotlin.uuid.Uuid

fun ByteArray.toDomainId(): String =
    if (this.isEmpty()) {
        ""
    } else {
        Uuid.fromByteArray(this).toString()
    }

fun String.toDbId(): ByteArray =
    if (this.isEmpty()) {
        byteArrayOf()
    } else {
        Uuid.parse(this).toByteArray()
    }

fun JSONObject.optLongList(
    key: String,
    default: List<Long>,
): List<Long> {
    val array = optJSONArray(key) ?: return default
    val result = ArrayList<Long>(array.length())

    for (i in 0 until array.length()) {
        val value = array.optLong(i)
        result.add(value)
    }
    if (result.isEmpty()) {
        return default
    }
    return result
}
