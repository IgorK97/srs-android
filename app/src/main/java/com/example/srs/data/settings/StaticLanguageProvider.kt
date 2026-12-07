package com.example.srs.data.settings

import com.example.srs.data.common.Languages
import com.example.srs.domain.contracts.speech.LanguageProvider
import com.example.srs.domain.models.Lang

class StaticLanguageProvider : LanguageProvider {
    override val languages: List<Lang> = Languages.all
}
