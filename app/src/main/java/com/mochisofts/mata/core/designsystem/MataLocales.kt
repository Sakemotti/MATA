package com.mochisofts.mata.core.designsystem

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.mochisofts.mata.R
import com.mochisofts.mata.core.common.displayLocaleForLanguageTag
import java.util.Locale

@Composable
fun mataDisplayLocale(): Locale = displayLocaleForLanguageTag(stringResource(R.string.display_locale_tag))

@Composable
fun mataOrdinal(number: Int): String = stringArrayResource(R.array.monthly_ordinals)[number - 1]
