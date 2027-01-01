package com.mochisofts.mata

import android.app.Activity
import android.app.Application
import android.content.res.Configuration
import android.content.res.Resources
import android.os.Bundle
import android.os.LocaleList
import androidx.test.runner.AndroidJUnitRunner
import java.util.Locale

/** Preserve the Japanese baseline; localization tests explicitly override their own context. */
class MataTestRunner : AndroidJUnitRunner() {
    override fun callApplicationOnCreate(app: Application) {
        Locale.setDefault(Locale.JAPAN)
        useJapanese(app.resources)
        useJapanese(targetContext.resources)
        super.callApplicationOnCreate(app)
    }

    override fun callActivityOnCreate(activity: Activity, icicle: Bundle?) {
        useJapanese(activity.resources)
        super.callActivityOnCreate(activity, icicle)
    }

    @Suppress("DEPRECATION")
    private fun useJapanese(resources: Resources) {
        val configuration = Configuration(resources.configuration).apply {
            setLocales(LocaleList(Locale.JAPAN))
        }
        resources.updateConfiguration(configuration, resources.displayMetrics)
    }
}
