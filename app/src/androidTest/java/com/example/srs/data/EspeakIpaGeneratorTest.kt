package com.example.srs.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.srs.data.common.Languages
import com.example.srs.data.ipa.EspeakIpaGenerator
import com.example.srs.domain.ipa.IpaSymbols
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Проверка, что нативная библиотека и данные собраны правильно (запускать на устройстве/эмуляторе). */
@RunWith(AndroidJUnit4::class)
class EspeakIpaGeneratorTest {
    private val generator = EspeakIpaGenerator(ApplicationProvider.getApplicationContext())

    @Test
    fun americanAndBritishGiveValidIpa() =
        runBlocking {
            for (lang in Languages.all) {
                val ipa = generator.generate("contender", lang)
                assertTrue("empty IPA for ${lang.tag}", ipa.startsWith("/") && ipa.length > 3)
                assertTrue("not IPA: $ipa", IpaSymbols.isValid(ipa))
                assertTrue("no stress mark: $ipa", ipa.contains('ˈ'))
            }
        }
}
