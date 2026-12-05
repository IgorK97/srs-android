package com.example.srs.data.db.entity.lookups

object CardTemplates {
    const val FORWARD = 0
    const val REVERSE = 1

    fun ordinals(noteTypeId: Int): List<Int> = listOf(FORWARD, REVERSE)
}
