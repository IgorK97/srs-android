package com.example.srs.data.mappers

import org.json.JSONObject
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
fun ByteArray.toDomainId(): String =
    if (isEmpty()) {
        ""
    } else {
        Uuid.fromByteArray(this).toString()
    }

fun String.toDbId(): ByteArray =
    if (isEmpty()) {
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

    for (i in 0 until array.length()) { // инфиксная функция
        when (val value = array.opt(i)) {
            is Number -> result.add(value.toLong())
            is String -> value.toLongOrNull()?.let(result::add)
        }
    }

    return result.ifEmpty { default }
}
