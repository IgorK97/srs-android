package com.example.srs.domain.models

data class DeckConfiguration(
    val initialEase: Double = 2.5,
    val minEase: Double = 1.3,
    val maxEase: Double = 2.5,
    val againDelta: Double = -0.6,
    val hardDelta: Double = -0.3,
    val easyDelta: Double = 0.15,
    val minInterval: Long = 1,
    val maxInterval: Long = 180,
    val graduatingInterval: Long = 1,
    val easyInterval: Long = 1,
    val learningSteps: List<Long> =
        listOf(
            15_000L,
            30_000L,
            60_000L,
            120_000L,
            300_000L,
            600_000L,
        ),
    val maxCountSteps: Long = 6,
    val newPerDay: Int = 20,
    val reviewsPerDay: Int = 200,
    val autoSpeak: Boolean = false,
    val ttsEnabled: Boolean = false,
    val ipaEnabled: Boolean = false,
)
