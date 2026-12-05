package com.example.srs.domain.contracts.speech

import com.example.srs.domain.models.Lang

interface LanguageProvider {
    val languages: List<Lang>
}
