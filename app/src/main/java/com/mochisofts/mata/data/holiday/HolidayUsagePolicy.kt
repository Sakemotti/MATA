package com.mochisofts.mata.data.holiday

import android.content.ComponentCallbacks
import android.content.Context
import android.content.res.Configuration
import com.mochisofts.mata.core.common.mataDisplayLocale
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOf

interface HolidayUsagePolicy {
    val enabled: Flow<Boolean>
    fun isEnabled(): Boolean
}

/** Follow the resolved app language, not the device country or the process default locale. */
@Singleton
class AppHolidayUsagePolicy @Inject constructor(
    @ApplicationContext private val context: Context,
) : HolidayUsagePolicy {
    override fun isEnabled(): Boolean = context.resources.mataDisplayLocale().language != "en"

    override val enabled: Flow<Boolean> = callbackFlow {
        val callbacks = object : ComponentCallbacks {
            override fun onConfigurationChanged(newConfig: Configuration) {
                trySend(isEnabled())
            }

            @Suppress("OVERRIDE_DEPRECATION")
            override fun onLowMemory() = Unit
        }
        context.registerComponentCallbacks(callbacks)
        trySend(isEnabled())
        awaitClose { context.unregisterComponentCallbacks(callbacks) }
    }.distinctUntilChanged()
}

/** Default for explicitly constructed repositories, including existing Japanese fixtures. */
internal object JapaneseHolidayUsagePolicy : HolidayUsagePolicy {
    override val enabled: Flow<Boolean> = flowOf(true)
    override fun isEnabled(): Boolean = true
}
