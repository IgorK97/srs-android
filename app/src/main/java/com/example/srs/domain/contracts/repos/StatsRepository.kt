package com.example.srs.domain.contracts.repos

import com.example.srs.domain.models.DeckStats
import kotlinx.coroutines.flow.Flow

interface StatsRepository {
    fun observe(deckId: String): Flow<DeckStats>
}
