package com.mochisofts.mata.data.holiday

import android.content.ComponentCallbacks
import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.mochisofts.mata.data.local.MataDatabase
import com.mochisofts.mata.data.repository.RoomHolidayRepository
import com.mochisofts.mata.domain.model.HolidaySnapshot
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HolidayLanguagePolicyTest {
    private val base = ApplicationProvider.getApplicationContext<Context>()
    private val clock = Clock.fixed(Instant.parse("2026-11-23T00:00:00Z"), ZoneId.of("Asia/Tokyo"))

    @Test fun onlyResolvedEnglishDisablesHolidaysIncludingAppSpecificOverride() {
        for ((tag, expected) in listOf("ja-JP" to true, "en-US" to false, "en-GB" to false, "fr-FR" to true)) {
            assertEquals(tag, expected, AppHolidayUsagePolicy(LanguageContext(base, tag)).isEnabled())
        }
    }

    @Test fun configurationChangesUpdateExistingObserversAndUnregisterOnCancellation() = runBlocking {
        val context = LanguageContext(base, "ja-JP")
        val policy = AppHolidayUsagePolicy(context)
        val values = Channel<Boolean>(Channel.UNLIMITED)
        val job = launch(Dispatchers.Default) { policy.enabled.collect { values.send(it) } }
        try {
            assertTrue(withTimeout(5_000) { values.receive() })
            context.changeLanguage("en-US")
            assertFalse(withTimeout(5_000) { values.receive() })
            context.changeLanguage("ja-JP")
            assertTrue(withTimeout(5_000) { values.receive() })
        } finally {
            job.cancelAndJoin()
        }
        assertEquals(0, context.callbackCount)
    }

    @Test fun japaneseCacheSurvivesEnglishAndReturnsWithoutAnotherHttpRequest() = runBlocking {
        val context = LanguageContext(base, "ja-JP")
        val database = Room.inMemoryDatabaseBuilder(base, MataDatabase::class.java).build()
        val client = CountingHolidayClient()
        val repository = repository(database, context, client)
        try {
            assertTrue(repository.refresh().successful)
            val cached = database.holidayDao().findAll()
            val states = database.holidayFetchStateDao().findForYears(listOf(2025, 2026, 2027))
            val values = Channel<HolidaySnapshot>(Channel.UNLIMITED)
            val job = launch(Dispatchers.Default) { repository.snapshot.collect { values.send(it) } }
            suspend fun awaitEnabled(enabled: Boolean): HolidaySnapshot = withTimeout(5_000) {
                var value = values.receive()
                while (value.holidaysEnabled != enabled) value = values.receive()
                value
            }
            try {
                assertTrue(LocalDate.of(2026, 11, 23) in awaitEnabled(true).dates)
                context.changeLanguage("en-US")
                val english = awaitEnabled(false)
                assertTrue(english.namesByDate.isEmpty())
                assertTrue(english.isDefinitive(2100))
                assertFalse(english.isProvisional(2026))
                assertTrue(repository.currentSnapshot().dates.isEmpty())
                assertFalse(repository.needsRefresh())
                assertTrue(repository.refresh().successful)
                assertEquals(1, client.calls)
                assertEquals(cached, database.holidayDao().findAll())
                assertEquals(states, database.holidayFetchStateDao().findForYears(listOf(2025, 2026, 2027)))

                context.changeLanguage("ja-JP")
                assertTrue(LocalDate.of(2026, 11, 23) in awaitEnabled(true).dates)
                assertEquals(cached, database.holidayDao().findAll())
                assertEquals(1, client.calls)
            } finally {
                job.cancelAndJoin()
            }
        } finally {
            database.close()
        }
        assertEquals(0, context.callbackCount)
    }

    @Test fun englishFreshInstallDoesNotFetchOrCreateHolidayCache() = runBlocking {
        val context = LanguageContext(base, "en-US")
        val database = Room.inMemoryDatabaseBuilder(base, MataDatabase::class.java).build()
        val client = CountingHolidayClient()
        val repository = repository(database, context, client)
        try {
            assertFalse(repository.needsRefresh())
            assertTrue(repository.refresh().successful)
            val snapshot = repository.currentSnapshot()
            assertFalse(snapshot.holidaysEnabled)
            assertTrue(snapshot.isDefinitive(2026))
            assertTrue(database.holidayDao().findAll().isEmpty())
            assertEquals(0, client.calls)
        } finally {
            database.close()
        }
    }

    private fun repository(database: MataDatabase, context: Context, client: HolidayHttpClient) =
        RoomHolidayRepository(database, database.holidayDao(), database.holidayFetchStateDao(),
            database.holidayUpdateStateDao(), client, clock, AppHolidayUsagePolicy(context))
}

private class LanguageContext(base: Context, tag: String) : ContextWrapper(base) {
    @Volatile private var localized = localizedContext(tag)
    private val callbacks = java.util.concurrent.CopyOnWriteArrayList<ComponentCallbacks>()
    val callbackCount: Int get() = callbacks.size
    override fun getResources(): Resources = localized.resources
    override fun registerComponentCallbacks(callback: ComponentCallbacks) { callbacks.add(callback) }
    override fun unregisterComponentCallbacks(callback: ComponentCallbacks) { callbacks.remove(callback) }
    fun changeLanguage(tag: String) {
        localized = localizedContext(tag)
        callbacks.forEach { it.onConfigurationChanged(localized.resources.configuration) }
    }
    private fun localizedContext(tag: String): Context = baseContext.createConfigurationContext(
        Configuration(baseContext.resources.configuration).apply { setLocales(LocaleList.forLanguageTags(tag)) },
    )
}

private class CountingHolidayClient : HolidayHttpClient {
    var calls = 0
    override suspend fun fetch(validators: HolidayHttpValidators?): HolidayHttpResponse {
        calls++
        return HolidayHttpResponse(200, """
            {"2025-01-01":"cached 2025","2026-11-23":"cached 2026","2027-01-01":"cached 2027"}
        """.trimIndent().toByteArray(Charsets.UTF_8))
    }
}
