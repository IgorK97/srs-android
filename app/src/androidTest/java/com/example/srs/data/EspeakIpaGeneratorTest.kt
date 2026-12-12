package com.example.srs.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.srs.data.common.Languages
import com.example.srs.data.ipa.EspeakIpaGenerator
import com.example.srs.domain.ipa.IpaSymbols
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class EspeakIpaGeneratorTest {
    private val generator = EspeakIpaGenerator(ApplicationProvider.getApplicationContext())

    @Test
    fun americanGivesValidIpa() =
        runBlocking {
            val lang = Languages.americanEnglish
            val ipa = generator.generate("contender", lang)
            assertTrue(
                "Пустая последовательность IPA ${lang.tag}",
                ipa.startsWith("/") && ipa.length > 3,
            )
            assertTrue("Невалидный IPA: $ipa", IpaSymbols.isValid(ipa))
            assertTrue("Нет ударения: $ipa", ipa.contains('ˈ'))
        }

    @Test
    fun britishGivesValidIpa() =
        runBlocking {
            val lang = Languages.britishEnglish
            val ipa = generator.generate("contender", lang)
            assertTrue("Пустая последовательность IPA ${lang.tag}", ipa.startsWith("/") && ipa.length > 3)
            assertTrue("Невалидный IPA: $ipa", IpaSymbols.isValid(ipa))
            assertTrue("Нет ударения: $ipa", ipa.contains('ˈ'))
        }
}
