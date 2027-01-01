package com.mochisofts.mata.core.common

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mochisofts.mata.R
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalizationResourcesTest {
    private fun context(tags: String): Context {
        val base = ApplicationProvider.getApplicationContext<Context>()
        return base.createConfigurationContext(Configuration(base.resources.configuration).apply {
            setLocales(LocaleList.forLanguageTags(tags))
        })
    }

    @Test fun englishIncludesActionsDatesAccessibilityAndWidgetPreview() {
        for (tag in listOf("en-US", "en-GB")) {
            val context = context(tag)
            assertEquals("Save", context.getString(R.string.action_save))
            assertEquals("Open menu", context.getString(R.string.content_description_open_menu))
            assertEquals("Today’s TODOs", context.getString(R.string.widget_header))
            assertEquals("Morning stretch", context.getString(R.string.widget_preview_todo_one))
            assertEquals("Mon, Nov 16, 2026", LocalDate.of(2026, 11, 16).format(
                DateTimeFormatter.ofPattern(context.getString(R.string.date_pattern_full),
                    context.resources.mataDisplayLocale()),
            ))
            assertEquals("MATA Dev", context.getString(R.string.app_name))
        }
    }

    @Test fun japaneseAndUnsupportedLanguagesKeepJapaneseResourcesAndBranding() {
        for (tag in listOf("ja-JP", "fr-FR")) {
            val context = context(tag)
            assertEquals("保存", context.getString(R.string.action_save))
            assertEquals("2026年11月16日（月）", LocalDate.of(2026, 11, 16).format(
                DateTimeFormatter.ofPattern(context.getString(R.string.date_pattern_full),
                    context.resources.mataDisplayLocale()),
            ))
            assertEquals("MATA Dev", context.getString(R.string.app_name))
        }
    }

    @Test fun multipleLanguagePreferencesSelectTheSameLanguageForTextAndDates() {
        assertEquals("保存", context("ja-JP,en-US").getString(R.string.action_save))
        assertEquals("Save", context("en-US,ja-JP").getString(R.string.action_save))
        for (tags in listOf("ja-JP,en-US", "en-US,ja-JP", "fr-FR,ja-JP,en-US", "fr-FR,en-GB,ja-JP")) {
            val context = context(tags)
            val expectedTag = if (context.getString(R.string.action_save) == "Save") "en" else "ja"
            assertEquals(tags, expectedTag, context.resources.mataDisplayLocale().language)
        }
    }

    @Test fun englishQuantitiesAndMonthlyOrdinalsAreLocalized() {
        val resources = context("en-US").resources
        assertEquals("1 minute", resources.getQuantityString(R.plurals.notification_minutes, 1, 1))
        assertEquals("2 minutes", resources.getQuantityString(R.plurals.notification_minutes, 2, 2))
        assertEquals("1 hour", resources.getQuantityString(R.plurals.notification_hours, 1, 1))
        assertEquals("2 hours", resources.getQuantityString(R.plurals.notification_hours, 2, 2))
        assertEquals("1 day", resources.getQuantityString(R.plurals.notification_days, 1, 1))
        assertEquals("2 days", resources.getQuantityString(R.plurals.notification_days, 2, 2))
        assertEquals("1 day after completion", resources.getQuantityString(R.plurals.recurrence_completion_days, 1, 1))
        assertEquals("Every 2 days", resources.getQuantityString(R.plurals.recurrence_interval_days, 2, 2))
        assertEquals(listOf("1st", "2nd", "3rd", "4th", "5th"), resources.getStringArray(R.array.monthly_ordinals).toList())
        assertEquals("1st Mon", resources.getString(R.string.todo_recurrence_nth_weekday_item_format, "1st", "Mon"))
        assertEquals("Due Nov 16", resources.getString(R.string.widget_due_date_format,
            resources.getStringArray(R.array.short_months)[10], 16))
    }
}
