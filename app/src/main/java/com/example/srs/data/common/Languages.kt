package com.example.srs.data.common

import com.example.srs.domain.models.Lang

object Languages {
    val americanEnglish = Lang("en-US", "English (American)", ipaVoice = "en-us")
    val britishEnglish = Lang("en-GB", "English (British)", ipaVoice = "en-gb-x-rp")

    val all: List<Lang> = listOf(americanEnglish, britishEnglish)

    val DEFAULT: Lang = americanEnglish

    fun byTag(tag: String?): Lang? = all.firstOrNull { it.tag == tag }
}
