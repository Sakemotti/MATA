package com.mochisofts.mata.core.common

import android.content.res.Resources
import com.mochisofts.mata.R
import java.util.Locale

fun displayLocaleForLanguageTag(tag: String): Locale =
    if (Locale.forLanguageTag(tag).language == "en") Locale.ENGLISH else Locale.JAPANESE

/** Android may fall back differently from the requested locale list. Match the actual strings. */
fun Resources.mataDisplayLocale(): Locale = displayLocaleForLanguageTag(getString(R.string.display_locale_tag))
