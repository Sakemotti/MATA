package com.mochisofts.mata.app.notification

import android.content.res.Configuration
import android.os.LocaleList
import androidx.test.platform.app.InstrumentationRegistry
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class LocalizationNotificationTest {
    private fun presenter(language: String): NotificationPresenter {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        return NotificationPresenter(base.createConfigurationContext(Configuration(base.resources.configuration).apply {
            setLocales(LocaleList.forLanguageTags(language))
        }))
    }

    @Test fun englishReminderUsesEnglishDateQuantityAndUnchangedCategoryName() {
        val date = LocalDate.of(2026, 11, 16)
        val now = date.atTime(12, 0).atZone(ZoneId.of("Asia/Tokyo"))
        assertEquals("家事 · Mon, Nov 16, 2026 · Due in 1 day", presenter("en-US").reminderBody(
            "家事", date, now.plusDays(1), now, false, null,
        ))
        assertEquals("Uncategorized · Mon, Nov 16, 2026 · Overdue by 2 hours", presenter("en-GB").reminderBody(
            null, date, now.minusHours(2), now, false, null,
        ))
    }

    @Test fun japaneseReminderKeepsJapaneseDateAndQuantity() {
        val date = LocalDate.of(2026, 11, 16)
        val now = date.atTime(12, 0).atZone(ZoneId.of("Asia/Tokyo"))
        assertEquals("家事・2026年11月16日（月）・期限まであと1日", presenter("ja-JP").reminderBody(
            "家事", date, now.plusDays(1), now, false, null,
        ))
    }
}
