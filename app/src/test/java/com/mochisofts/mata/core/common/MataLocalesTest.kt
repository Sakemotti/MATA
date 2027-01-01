package com.mochisofts.mata.core.common

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class MataLocalesTest {
    @Test fun supportedLanguageTagsUseTheResourceLanguage() {
        assertEquals(Locale.ENGLISH, displayLocaleForLanguageTag("en-US"))
        assertEquals(Locale.ENGLISH, displayLocaleForLanguageTag("en-GB"))
        assertEquals(Locale.JAPANESE, displayLocaleForLanguageTag("ja-JP"))
    }

    @Test fun unsupportedOrEmptyPreferencesKeepJapaneseFallback() {
        assertEquals(Locale.JAPANESE, displayLocaleForLanguageTag("fr-FR"))
        assertEquals(Locale.JAPANESE, displayLocaleForLanguageTag(""))
    }

    @Test fun englishDateDoesNotUseTheProcessLanguage() {
        val locale = displayLocaleForLanguageTag("en")
        assertEquals("Mon, Nov 16, 2026", LocalDate.of(2026, 11, 16)
            .format(DateTimeFormatter.ofPattern("EEE, MMM d, yyyy", locale)))
    }
}
