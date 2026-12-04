package com.example.srs.data.settings

import com.example.srs.data.Languages
import com.example.srs.domain.Lang
import com.example.srs.domain.LanguageProvider

class StaticLanguageProvider : LanguageProvider {
    override val languages: List<Lang> = Languages.all
}
