package com.mochisofts.mata.core.common

import android.content.Context
import android.content.ContextWrapper
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.mochisofts.mata.core.designsystem.MataTheme
import com.mochisofts.mata.domain.model.AppTheme
import com.mochisofts.mata.domain.model.RecurrenceRule
import com.mochisofts.mata.domain.model.RecurrenceType
import com.mochisofts.mata.domain.model.Todo
import com.mochisofts.mata.ui.calendar.CalendarHistoryUiState
import com.mochisofts.mata.ui.calendar.MonthControls
import com.mochisofts.mata.ui.todolist.recurrenceSummary
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Rule
import org.junit.Test

@Composable
internal fun LocaleTestContent(
    language: String,
    appTheme: AppTheme = AppTheme.LIGHT,
    fontScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val base = LocalContext.current
    val configuration = LocalConfiguration.current
    val context = remember(language, base, configuration) {
        // Use the target app's resources independently of the test host's configuration.
        // The wrapper retains the host Activity's result/saved-state owner chain.
        val target = ApplicationProvider.getApplicationContext<Context>()
        val localizedResources = target.createConfigurationContext(
            Configuration(target.resources.configuration).apply {
                setLocales(LocaleList.forLanguageTags(language))
            },
        ).resources
        object : ContextWrapper(base) {
            override fun getResources(): Resources = localizedResources
        }
    }
    val density = LocalDensity.current
    CompositionLocalProvider(
        LocalContext provides context,
        LocalConfiguration provides context.resources.configuration,
        LocalResources provides context.resources,
        LocalDensity provides Density(density.density, fontScale),
    ) {
        MataTheme(appTheme = appTheme, useDynamicColor = false, content = content)
    }
}

class LocalizationUiTest {
    @get:Rule val composeRule = createComposeRule()

    @Test fun appLanguageChangesMonthNamesAndRecurrenceWithoutChangingUserData() {
        val language = mutableStateOf("en-US")
        val date = LocalDate.of(2026, 11, 16)
        val todo = Todo("locale", "日本語のままのタイトル", "説明", null, date, null,
            RecurrenceRule(RecurrenceType.AFTER_COMPLETION_DAYS, intervalDays = 1), null, 1, null, 0)
        composeRule.setContent {
            LocaleTestContent(language.value) {
                Column(Modifier.width(320.dp)) {
                    MonthControls(CalendarHistoryUiState(YearMonth.from(date), date, date), {}, {}, {})
                    Text(recurrenceSummary(todo))
                    Text(todo.title)
                }
            }
        }
        composeRule.onNodeWithText("November 2026").assertIsDisplayed()
        composeRule.onNodeWithText("1 day after completion").assertIsDisplayed()
        composeRule.onNodeWithText(todo.title).assertIsDisplayed()
        composeRule.runOnIdle { language.value = "ja-JP" }
        composeRule.onNodeWithText("2026年11月").assertIsDisplayed()
        composeRule.onNodeWithText("前回完了日から1日後").assertIsDisplayed()
        composeRule.onNodeWithText(todo.title).assertIsDisplayed()
    }
}
