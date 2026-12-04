package com.example.srs.domain.models

import com.example.srs.domain.utils.Rating

data class PronunciationResult(
    val word: String,
    val phonemes: List<PhonemeResult>,
    val message: String,
    val hasErrors: Boolean,
    val suggested: Rating,
)
