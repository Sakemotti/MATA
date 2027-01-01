package com.mochisofts.mata.domain.model

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HolidayUsageTest {
    @Test fun disabledHolidaysAreDefinitiveWithoutCacheOrYearLimits() {
        val snapshot = HolidaySnapshot(holidaysEnabled = false)
        for (year in listOf(1900, 2026, 2100)) {
            assertTrue(snapshot.isDefinitive(year))
            assertFalse(snapshot.isProvisional(year))
            assertFalse(snapshot.isStale(year))
            assertEquals(HolidayYearStatus.AVAILABLE_CURRENT, snapshot.statusFor(year))
        }
    }

    @Test fun disabledHolidaysDoNotExposeCachedDatesOrStaleWarnings() {
        val date = LocalDate.of(2026, 11, 23)
        val snapshot = HolidaySnapshot(
            namesByDate = mapOf(date to "cached holiday"),
            yearStates = mapOf(2026 to HolidayYearState(2026, HolidayYearStatus.FAILED_WITH_CACHE, true)),
            holidaysEnabled = false,
        )
        assertTrue(snapshot.dates.isEmpty())
        assertNull(snapshot.holidayName(date))
        assertFalse(snapshot.isStale(2026))
    }

    @Test fun enabledHolidaysKeepJapaneseCacheAndUnavailableState() {
        val date = LocalDate.of(2026, 11, 23)
        val snapshot = HolidaySnapshot(namesByDate = mapOf(date to "cached holiday"))
        assertEquals(setOf(date), snapshot.dates)
        assertEquals("cached holiday", snapshot.holidayName(date))
        assertTrue(snapshot.isProvisional(2026))
    }
}
