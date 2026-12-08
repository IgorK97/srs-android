package com.example.srs.domain.models

import com.example.srs.domain.utils.NO_ID

data class Note(
    val id: String = NO_ID,
    val deckId: String,
    val front: String,
    val back: String,
    val ipa: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
