package com.mochisofts.mata.ui.todoeditor

import androidx.compose.runtime.mutableStateOf
import android.graphics.Bitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import androidx.test.platform.app.InstrumentationRegistry
import com.mochisofts.mata.R
import com.mochisofts.mata.core.common.LocaleTestContent
import com.mochisofts.mata.core.designsystem.MataTheme
import com.mochisofts.mata.core.navigation.TODO_EDITOR_CATEGORY_RESULT_KEY
import com.mochisofts.mata.core.navigation.todoEditorSavedMessageRes
import com.mochisofts.mata.domain.model.AppTheme
import com.mochisofts.mata.domain.model.Category
import com.mochisofts.mata.domain.model.HolidayRefreshResult
import com.mochisofts.mata.domain.model.HolidaySnapshot
import com.mochisofts.mata.domain.model.IncompleteTodoRegistration
import com.mochisofts.mata.domain.model.IncompleteTodoSource
import com.mochisofts.mata.domain.model.NotificationSystemState
import com.mochisofts.mata.domain.model.RecurrenceRule
import com.mochisofts.mata.domain.model.RecurrenceType
import com.mochisofts.mata.domain.model.Todo
import com.mochisofts.mata.domain.model.TodoNotification
import com.mochisofts.mata.domain.model.TodoOccurrence
import com.mochisofts.mata.domain.repository.CategoryRepository
import com.mochisofts.mata.domain.repository.HolidayRepository
import com.mochisofts.mata.domain.repository.NotificationScheduler
import com.mochisofts.mata.domain.repository.SettingsRepository
import com.mochisofts.mata.domain.repository.TodoRepository
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TodoEditorScreenSpecCoverageTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun te001_newAndEditUseIndependentFullScreenModes() {
        val newViewModel = viewModel()
        val editViewModel = viewModel(todo = existingTodo())
        val displayedViewModel = mutableStateOf(newViewModel)
        setScreen(displayedViewModel)

        waitForText(text(R.string.todo_editor_add_title))
        composeRule.onNodeWithContentDescription(text(R.string.action_back)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.todo_editor_section_basic_information))
            .assertIsDisplayed()

        composeRule.runOnIdle { displayedViewModel.value = editViewModel }
        waitForText(text(R.string.todo_editor_edit_title))
        composeRule.onNodeWithText(existingTodo().title).assertIsDisplayed()
    }

    @Test
    fun te002_modesUseExpectedInitialValuesAndOnlyEditHasDestructiveActions() {
        val newViewModel = viewModel()
        val editTodo = existingTodo()
        val editViewModel = viewModel(todo = editTodo)
        val displayedViewModel = mutableStateOf(newViewModel)
        val savedMessages = mutableListOf<Int>()
        setScreen(displayedViewModel, onSaved = { isNew ->
            savedMessages += todoEditorSavedMessageRes(isNew)
        })

        waitForText(text(R.string.todo_editor_add_title))
        assertEquals("", newViewModel.uiState.value.title)
        assertEquals(TODAY, newViewModel.uiState.value.startDate)
        composeRule.onNodeWithContentDescription(text(R.string.content_description_archive_todo))
            .assertDoesNotExist()
        composeRule.onNodeWithContentDescription(text(R.string.content_description_delete_todo))
            .assertDoesNotExist()

        composeRule.runOnIdle { displayedViewModel.value = editViewModel }
        waitForText(text(R.string.todo_editor_edit_title))
        composeRule.onNode(hasSetTextAction() and hasText(editTodo.title)).assertIsDisplayed()
        composeRule.onNodeWithContentDescription(text(R.string.content_description_archive_todo))
            .assertIsDisplayed()
        composeRule.onNodeWithContentDescription(text(R.string.content_description_delete_todo))
            .assertIsDisplayed()
        composeRule.runOnIdle { editViewModel.setTitle("updated title") }
        composeRule.onNodeWithText(text(R.string.action_save)).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) {
            savedMessages == listOf(R.string.message_todo_updated)
        }
    }

    @Test
    fun te004_categoryMenuKeepsUncategorizedFirstAndRepositoryOrderWithSingleSelection() {
        val categories = listOf(
            Category("second", "Second", 2, "Home", 1),
            Category("first", "First", 4, "SportsEsports", 0),
        )
        val viewModel = viewModel(categories = categories)
        setScreen(mutableStateOf(viewModel))
        waitForText(text(R.string.todo_editor_add_title))

        composeRule.onNode(
            hasText(text(R.string.label_uncategorized)) and hasClickAction(),
        ).performClick()
        val uncategorizedMenuTop = composeRule.onNodeWithTag(TODO_EDITOR_UNCATEGORIZED_MENU_TAG)
            .fetchSemanticsNode().boundsInRoot.top
        val secondTop = composeRule.onNodeWithTag(todoEditorCategoryMenuTag("second"))
            .fetchSemanticsNode().boundsInRoot.top
        val firstTop = composeRule.onNodeWithTag(todoEditorCategoryMenuTag("first"))
            .fetchSemanticsNode().boundsInRoot.top
        assertTrue(uncategorizedMenuTop < secondTop)
        assertTrue(secondTop < firstTop)

        composeRule.onNodeWithText("First").performClick()
        composeRule.runOnIdle { assertEquals("first", viewModel.uiState.value.categoryId) }
        composeRule.onNode(
            hasText("First") and hasClickAction(),
        ).performClick()
        composeRule.onNodeWithText("Second").performClick()
        composeRule.runOnIdle { assertEquals("second", viewModel.uiState.value.categoryId) }
    }

    @Test
    fun te005_openingCategoryCreationKeepsDraftAndCancelKeepsPreviousSelection() {
        val category = Category("selected", "Selected", 2, "Home", 0)
        val viewModel = viewModel(categories = listOf(category))
        var addCategoryCount = 0
        setScreen(
            displayedViewModel = mutableStateOf(viewModel),
            onAddCategory = { addCategoryCount += 1 },
        )
        waitForText(text(R.string.todo_editor_add_title))

        composeRule.runOnIdle {
            viewModel.setTitle("入力途中のTODO")
            viewModel.setDescription("カテゴリ画面との往復後も保持")
            viewModel.setCategory(category.id)
        }
        composeRule.onNode(hasText(category.name) and hasClickAction()).performClick()
        composeRule.onNodeWithTag(TODO_EDITOR_ADD_CATEGORY_TAG).performClick()

        composeRule.runOnIdle {
            assertEquals(1, addCategoryCount)
            assertEquals("入力途中のTODO", viewModel.uiState.value.title)
            assertEquals("カテゴリ画面との往復後も保持", viewModel.uiState.value.description)
            assertEquals(category.id, viewModel.uiState.value.categoryId)
        }
    }

    @Test
    fun cm020_categoryCreateSaveSelectsNewCategoryWhileDiscardKeepsOriginalDraft() {
        val original = Category("selected", "変更前", 2, "Home", 0)
        val created = Category("created", "新規カテゴリ", 4, "Work", 1)
        val savedStateHandle = SavedStateHandle(
            mapOf("todoId" to null, "initialDate" to null),
        )
        val categoryRepository = TodoEditorTestCategoryRepository(listOf(original))
        val viewModel = TodoEditorViewModel(
            savedStateHandle = savedStateHandle,
            todoRepository = TodoEditorTestTodoRepository(null, emptyList()),
            categoryRepository = categoryRepository,
            settingsRepository = TodoEditorTestSettingsRepository(),
            notificationScheduler = TodoEditorTestNotificationScheduler(),
            holidayRepository = TodoEditorTestHolidayRepository(),
            clock = FIXED_CLOCK,
        )
        var categoryEditorOpenCount = 0
        setScreen(
            displayedViewModel = mutableStateOf(viewModel),
            onAddCategory = { categoryEditorOpenCount += 1 },
        )
        waitForText(text(R.string.todo_editor_add_title))

        composeRule.runOnIdle {
            viewModel.setTitle("入力途中のTODO")
            viewModel.setDescription("カテゴリ画面との往復後も保持")
            viewModel.setCategory(original.id)
        }
        composeRule.onNode(hasText(original.name) and hasClickAction()).performClick()
        composeRule.onNodeWithTag(TODO_EDITOR_ADD_CATEGORY_TAG).performClick()

        // カテゴリ編集を破棄した場合は結果を返さないため、元の選択と下書きを維持する。
        composeRule.runOnIdle {
            assertEquals(1, categoryEditorOpenCount)
            assertEquals("入力途中のTODO", viewModel.uiState.value.title)
            assertEquals("カテゴリ画面との往復後も保持", viewModel.uiState.value.description)
            assertEquals(original.id, viewModel.uiState.value.categoryId)

            // 保存時だけ新規カテゴリと結果IDが到着する。
            categoryRepository.replace(listOf(original, created))
            savedStateHandle[TODO_EDITOR_CATEGORY_RESULT_KEY] = created.id
        }
        composeRule.waitUntil(timeoutMillis = 5_000) {
            viewModel.uiState.value.categoryId == created.id
        }

        composeRule.runOnIdle {
            assertEquals("入力途中のTODO", viewModel.uiState.value.title)
            assertEquals("カテゴリ画面との往復後も保持", viewModel.uiState.value.description)
            assertEquals(created.id, viewModel.uiState.value.categoryId)
            assertEquals(null, savedStateHandle.get<String>(TODO_EDITOR_CATEGORY_RESULT_KEY))
        }
    }

    @Test
    fun te008_onceAndRepeatingModesShowTheirOwnDateControls() {
        val viewModel = viewModel()
        setScreen(mutableStateOf(viewModel))
        waitForText(text(R.string.todo_editor_add_title))

        composeRule.onNodeWithContentDescription(
            fieldDescription(R.string.todo_editor_execution_date_label, japaneseDate(TODAY)),
        ).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.todo_editor_specify_end_date)).assertDoesNotExist()

        composeRule.runOnIdle { viewModel.setRecurrence(RecurrenceType.DAILY) }
        composeRule.onNodeWithContentDescription(
            fieldDescription(R.string.todo_editor_start_date_label, japaneseDate(TODAY)),
        ).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.todo_editor_specify_end_date))
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.todo_editor_indefinite))
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.todo_editor_due_date_label)).assertDoesNotExist()
    }

    @Test
    fun dependencyUpgrade_numberDropdownsKeepRecurrenceSelectionsWorking() {
        val viewModel = viewModel()
        setScreen(mutableStateOf(viewModel))
        waitForText(text(R.string.todo_editor_add_title))

        composeRule.runOnIdle { viewModel.setRecurrence(RecurrenceType.WEEKLY_COUNT) }
        composeRule.onNode(
            hasText(text(R.string.todo_editor_period_weeks_label)) and hasClickAction(),
        ).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.todo_editor_week_count_format, 2)).performClick()
        composeRule.runOnIdle { assertEquals(2, viewModel.uiState.value.periodWeeks) }
        composeRule.onNode(
            hasText(text(R.string.todo_editor_weekly_count_label)) and hasClickAction(),
        ).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.todo_editor_count_format, 3)).performClick()
        composeRule.runOnIdle { assertEquals(3, viewModel.uiState.value.weeklyCount) }

        composeRule.runOnIdle { viewModel.setRecurrence(RecurrenceType.MONTHLY_DAY) }
        composeRule.onNode(
            hasText(text(R.string.todo_editor_monthly_day_label)) and hasClickAction(),
        ).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.todo_editor_day_count_format, 2)).performClick()
        composeRule.runOnIdle { assertEquals(2, viewModel.uiState.value.monthlyDay) }

        composeRule.runOnIdle { viewModel.setRecurrence(RecurrenceType.MONTHLY_COUNT) }
        composeRule.onNode(
            hasText(text(R.string.todo_editor_monthly_count_label)) and hasClickAction(),
        ).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.todo_editor_count_format, 3)).performClick()
        composeRule.runOnIdle { assertEquals(3, viewModel.uiState.value.monthlyCount) }
    }

    @Test
    fun te013_schedulePreviewShowsThreeFixedDatesAndLiveCountProgress() {
        val todo = existingTodo().copy(startDate = TODAY.minusDays(14))
        val completedDates = listOf(TODAY.minusDays(1), TODAY)
        val viewModel = viewModel(todo = todo, completedDates = completedDates)
        setScreen(mutableStateOf(viewModel))
        waitForText(text(R.string.todo_editor_edit_title))

        composeRule.onNodeWithTag(todoEditorFixedPreviewTag(0))
            .performScrollTo()
            .assertTextEquals(japaneseDate(TODAY))
        composeRule.onNodeWithTag(todoEditorFixedPreviewTag(1))
            .assertTextEquals(japaneseDate(TODAY.plusDays(1)))
        composeRule.onNodeWithTag(todoEditorFixedPreviewTag(2))
            .assertTextEquals(japaneseDate(TODAY.plusDays(2)))
        composeRule.onNodeWithTag(todoEditorFixedPreviewTag(3)).assertDoesNotExist()

        composeRule.runOnIdle {
            viewModel.setRecurrence(RecurrenceType.WEEKLY_COUNT)
            viewModel.setWeeklyCount(3)
            viewModel.setPeriodWeeks(1)
        }
        composeRule.onNodeWithTag(TODO_EDITOR_COUNT_PREVIEW_TAG)
            .performScrollTo()
            .assertTextEquals(
                text(
                    R.string.todo_editor_count_preview_format,
                    japaneseDate(LocalDate.of(2026, 9, 14)),
                    japaneseDate(LocalDate.of(2026, 9, 20)),
                    3,
                    2,
                    1,
                ),
            )

        composeRule.runOnIdle { viewModel.setWeeklyCount(1) }
        composeRule.onNodeWithTag(TODO_EDITOR_COUNT_PREVIEW_TAG)
            .assertTextEquals(
                text(
                    R.string.todo_editor_count_preview_format,
                    japaneseDate(LocalDate.of(2026, 9, 14)),
                    japaneseDate(LocalDate.of(2026, 9, 20)),
                    1,
                    2,
                    0,
                ),
            )
    }

    @Test
    fun te024_saveIsEnabledOnlyForAValidDirtyDraftAndDisablesAfterRevert() {
        val todo = existingTodo()
        val viewModel = viewModel(todo = todo)
        setScreen(mutableStateOf(viewModel))
        waitForText(text(R.string.todo_editor_edit_title))
        val save = composeRule.onNodeWithText(text(R.string.action_save))

        save.assertIsNotEnabled()
        composeRule.runOnIdle { viewModel.setDescription("changed") }
        save.assertIsEnabled()
        composeRule.runOnIdle { viewModel.setTitle("") }
        save.assertIsNotEnabled()
        composeRule.runOnIdle { viewModel.setTitle(todo.title) }
        save.assertIsEnabled()
        composeRule.runOnIdle { viewModel.setDescription(todo.description) }
        save.assertIsNotEnabled()
    }

    @Test
    fun incompleteReRegistrationSavesPrefilledDraftWithoutManualChanges() {
        val original = existingTodo()
        val repository = TodoEditorTestTodoRepository(original, emptyList())
        val result = CompletableDeferred<Result<String>>()
        repository.registrationResult = result
        val viewModel = reRegistrationViewModel(original, repository)
        val savedModes = mutableListOf<Boolean>()
        setScreen(mutableStateOf(viewModel), onSaved = { savedModes += it })
        waitForText(text(R.string.incomplete_register_explanation))
        val save = composeRule.onNodeWithText(text(R.string.action_save))

        composeRule.runOnIdle {
            assertTrue(viewModel.uiState.value.isReRegistration)
            assertEquals(false, viewModel.uiState.value.isDirty)
        }
        save.assertIsEnabled()
        composeRule.runOnIdle { viewModel.setTitle("") }
        save.assertIsNotEnabled()
        composeRule.runOnIdle { viewModel.setTitle(original.title) }
        save.assertIsEnabled().performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { repository.registrations.size == 1 }
        save.assertIsNotEnabled()
        composeRule.runOnIdle {
            val (source, registration) = repository.registrations.single()
            assertEquals(IncompleteTodoSource(original.id, TODAY.minusDays(1)), source)
            assertEquals(original.title, registration.title)
            assertEquals(TODAY, registration.startDate)
            assertEquals(RecurrenceType.ONCE, registration.recurrenceRule.type)
            assertTrue(savedModes.isEmpty())
            result.complete(Result.success("re-registered"))
        }
        composeRule.waitUntil(timeoutMillis = 5_000) { savedModes == listOf(true) }
        save.assertIsNotEnabled()
        composeRule.runOnIdle { assertEquals(1, repository.registrations.size) }
    }

    @Test
    fun incompleteReRegistrationCanBeCancelledWithoutSavingOrDiscardPrompt() {
        val original = existingTodo()
        val repository = TodoEditorTestTodoRepository(original, emptyList())
        var backCount = 0
        setScreen(
            mutableStateOf(reRegistrationViewModel(original, repository)),
            onBack = { backCount += 1 },
        )
        waitForText(text(R.string.incomplete_register_explanation))

        composeRule.onNodeWithContentDescription(text(R.string.action_back)).performClick()
        composeRule.onNodeWithText(text(R.string.dialog_discard_changes_title)).assertDoesNotExist()
        composeRule.runOnIdle {
            assertEquals(1, backCount)
            assertTrue(repository.registrations.isEmpty())
        }
    }

    @Test
    fun te026_saveReportsNewOrEditModeForListNavigationAndMessageSelection() {
        val newViewModel = viewModel()
        val editViewModel = viewModel(todo = existingTodo())
        val displayedViewModel = mutableStateOf(newViewModel)
        val savedModes = mutableListOf<Boolean>()
        val savedMessages = mutableListOf<Int>()
        setScreen(displayedViewModel, onSaved = { isNew ->
            savedModes += isNew
            savedMessages += todoEditorSavedMessageRes(isNew)
        })
        waitForText(text(R.string.todo_editor_add_title))

        composeRule.runOnIdle { newViewModel.setTitle("new todo") }
        composeRule.onNodeWithText(text(R.string.action_save)).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { savedModes == listOf(true) }
        composeRule.runOnIdle {
            assertEquals(listOf(R.string.message_todo_added), savedMessages)
        }

        composeRule.runOnIdle { displayedViewModel.value = editViewModel }
        waitForText(text(R.string.todo_editor_edit_title))
        composeRule.runOnIdle { editViewModel.setTitle("edited todo") }
        composeRule.onNodeWithText(text(R.string.action_save)).performClick()
        composeRule.waitUntil(timeoutMillis = 5_000) { savedModes == listOf(true, false) }
        composeRule.runOnIdle {
            assertEquals(
                listOf(R.string.message_todo_added, R.string.message_todo_updated),
                savedMessages,
            )
        }
    }

    @Test
    fun te027_backConfirmsOnlyDirtyDraftAndContinueOrDiscardBehaveAsSelected() {
        val viewModel = viewModel()
        var backCount = 0
        setScreen(mutableStateOf(viewModel), onBack = { backCount += 1 })
        waitForText(text(R.string.todo_editor_add_title))

        composeRule.onNodeWithContentDescription(text(R.string.action_back)).performClick()
        composeRule.runOnIdle { assertEquals(1, backCount) }
        composeRule.onNodeWithText(text(R.string.dialog_discard_changes_title)).assertDoesNotExist()

        composeRule.runOnIdle { viewModel.setTitle("draft") }
        composeRule.onNodeWithContentDescription(text(R.string.action_back)).performClick()
        composeRule.onNodeWithText(text(R.string.dialog_discard_changes_title)).assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.action_continue_editing)).performClick()
        composeRule.onNode(hasSetTextAction() and hasText("draft")).assertIsDisplayed()
        composeRule.runOnIdle { assertEquals(1, backCount) }

        composeRule.onNodeWithContentDescription(text(R.string.action_back)).performClick()
        composeRule.onNodeWithText(text(R.string.action_discard)).performClick()
        composeRule.runOnIdle { assertEquals(2, backCount) }
    }

    @Test
    fun te029_scrollRestoresWhileAnOpenSelectionSheetCloses() {
        val viewModel = viewModel()
        val restorationTester = StateRestorationTester(composeRule)
        restorationTester.setContent {
            MataTheme(useDynamicColor = false) {
                TodoEditorScreen(
                    onBack = {},
                    onSaved = {},
                    onNotFound = {},
                    viewModel = viewModel,
                )
            }
        }
        waitForText(text(R.string.todo_editor_add_title))
        composeRule.onNodeWithText(text(R.string.action_add_notification))
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.onAllNodesWithText(text(R.string.todo_editor_add_notification_title))
            .assertCountEquals(2)

        restorationTester.emulateSavedInstanceStateRestore()

        composeRule.onAllNodesWithText(text(R.string.todo_editor_add_notification_title))
            .assertCountEquals(1)
        composeRule.onNodeWithText(text(R.string.action_add_notification)).assertIsDisplayed()
        composeRule.onNodeWithTag(TODO_EDITOR_TITLE_TAG).assertIsNotDisplayed()
    }

    @Test
    fun ted02_newEditorFocusesTitleAndKeepsSaveReachableWhileEnteringText() {
        val viewModel = viewModel()
        setScreen(mutableStateOf(viewModel))
        waitForText(text(R.string.todo_editor_add_title))

        composeRule.onNodeWithTag(TODO_EDITOR_TITLE_TAG)
            .assertIsFocused()
            .performTextInput("IME入力")
        composeRule.onNodeWithText(text(R.string.action_add_notification))
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.action_save)).assertIsDisplayed().assertIsEnabled()
        composeRule.runOnIdle { assertEquals("IME入力", viewModel.uiState.value.title) }
    }

    @Test
    fun r355_completionModeSelectsOneKnownDateAndForcesCarryOverOn() {
        val viewModel = viewModel()
        setScreen(mutableStateOf(viewModel))
        waitForText(text(R.string.todo_editor_add_title))

        composeRule.onNodeWithContentDescription(
            fieldDescription(R.string.todo_editor_recurrence_label, text(R.string.label_no_recurrence)),
        ).performScrollTo().performClick()
        composeRule.onNodeWithText(text(R.string.label_after_completion_days))
            .performScrollTo().performClick()
        composeRule.runOnIdle {
            assertEquals(RecurrenceType.AFTER_COMPLETION_DAYS, viewModel.uiState.value.recurrenceType)
            viewModel.setTitle("完了日基準の繰り返し")
            viewModel.setIntervalDays("3")
        }

        composeRule.onNodeWithTag(TODO_EDITOR_CARRY_OVER_TAG)
            .performScrollTo().assertIsOn().assertIsNotEnabled()
        composeRule.onNodeWithText(text(R.string.todo_editor_completion_carry_over))
            .assertIsDisplayed()
        composeRule.onNodeWithTag(todoEditorFixedPreviewTag(0))
            .performScrollTo().assertTextEquals(japaneseDate(TODAY))
        composeRule.onNodeWithTag(todoEditorFixedPreviewTag(1)).assertDoesNotExist()
        composeRule.onNodeWithText(text(R.string.todo_editor_completion_schedule_description))
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(text(R.string.action_save)).assertIsEnabled()

        composeRule.runOnIdle { viewModel.setIntervalDays("") }
        composeRule.onNodeWithText(text(R.string.action_save)).assertIsNotEnabled()
    }

    @Test
    fun l356_englishEditorKeepsActionsReachableAcrossThemesAndLargeText() {
        val original = existingTodo().copy(title = "朝のストレッチ")
        val viewModel = viewModel(todo = original, holidaySnapshot = HolidaySnapshot(holidaysEnabled = false))
        val appearance = mutableStateOf(AppTheme.LIGHT to 1f)
        composeRule.setContent {
            LocaleTestContent("en-US", appearance.value.first, appearance.value.second) {
                TodoEditorScreen(onBack = {}, onSaved = {}, onNotFound = {}, viewModel = viewModel)
            }
        }
        waitForText("Edit TODO")
        composeRule.onNodeWithText(original.title).assertIsDisplayed()
        composeRule.runOnIdle { viewModel.setRecurrence(RecurrenceType.MONTHLY_NTH_WEEKDAYS) }
        composeRule.onNodeWithText("1st").performScrollTo().assertIsDisplayed()
        composeRule.runOnIdle { viewModel.setRecurrence(RecurrenceType.WEEKDAYS) }
        composeRule.onNodeWithText("Public holidays are not used in English. Weekdays means Monday to Friday; weekends means Saturday and Sunday only.")
            .performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Japanese holiday data is unavailable. Schedules are provisional.").assertDoesNotExist()
        composeRule.runOnIdle {
            viewModel.setRecurrence(RecurrenceType.AFTER_COMPLETION_DAYS)
            viewModel.setIntervalDays("1")
        }
        for (theme in listOf(AppTheme.LIGHT, AppTheme.DARK)) {
            for (fontScale in listOf(1f, 2f)) {
                composeRule.runOnIdle { appearance.value = theme to fontScale }
                composeRule.onNodeWithTag(TODO_EDITOR_CARRY_OVER_TAG)
                    .performScrollTo().assertIsOn().assertIsNotEnabled()
                composeRule.onNodeWithText("Save").assertIsDisplayed().assertIsEnabled()
                composeRule.onNodeWithContentDescription("Back").assertIsDisplayed()
                composeRule.runOnIdle { assertEquals(original.title, viewModel.uiState.value.title) }
                val directory = InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null)!!
                val file = java.io.File(directory, "english-editor-${theme.name}-${fontScale}.png")
                file.outputStream().use { output ->
                    composeRule.onRoot().captureToImage().asAndroidBitmap()
                        .compress(Bitmap.CompressFormat.PNG, 100, output)
                }
            }
        }
    }

    private fun setScreen(
        displayedViewModel: androidx.compose.runtime.MutableState<TodoEditorViewModel>,
        onBack: () -> Unit = {},
        onAddCategory: () -> Unit = {},
        onSaved: (Boolean) -> Unit = {},
    ) {
        composeRule.setContent {
            MataTheme(useDynamicColor = false) {
                TodoEditorScreen(
                    onBack = onBack,
                    onAddCategory = onAddCategory,
                    onSaved = onSaved,
                    onNotFound = {},
                    viewModel = displayedViewModel.value,
                )
            }
        }
    }

    private fun viewModel(
        todo: Todo? = null,
        categories: List<Category> = emptyList(),
        completedDates: List<LocalDate> = emptyList(),
        holidaySnapshot: HolidaySnapshot = HolidaySnapshot(),
    ) = TodoEditorViewModel(
        savedStateHandle = SavedStateHandle(mapOf("todoId" to todo?.id, "initialDate" to null)),
        todoRepository = TodoEditorTestTodoRepository(todo, completedDates),
        categoryRepository = TodoEditorTestCategoryRepository(categories),
        settingsRepository = TodoEditorTestSettingsRepository(),
        notificationScheduler = TodoEditorTestNotificationScheduler(),
        holidayRepository = TodoEditorTestHolidayRepository(holidaySnapshot),
        clock = FIXED_CLOCK,
    )

    private fun existingTodo() = Todo(
        id = "existing",
        title = "Existing todo",
        description = "original description",
        categoryId = null,
        startDate = TODAY,
        endDate = null,
        recurrenceRule = RecurrenceRule.daily(),
        dueMinutes = 9 * 60,
        definitionRevision = 1,
        archivedAt = null,
        createdAt = 1,
    )

    private fun reRegistrationViewModel(
        original: Todo,
        repository: TodoEditorTestTodoRepository,
    ) = TodoEditorViewModel(
        savedStateHandle = SavedStateHandle(
            mapOf(
                "incompleteTodoId" to original.id,
                "incompleteThroughDate" to TODAY.minusDays(1).toString(),
            ),
        ),
        todoRepository = repository,
        categoryRepository = TodoEditorTestCategoryRepository(emptyList()),
        settingsRepository = TodoEditorTestSettingsRepository(),
        notificationScheduler = TodoEditorTestNotificationScheduler(),
        holidayRepository = TodoEditorTestHolidayRepository(),
        clock = FIXED_CLOCK,
    )

    private fun waitForText(value: String) {
        composeRule.waitUntil(timeoutMillis = 5_000) {
            composeRule.onAllNodesWithText(value).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun fieldDescription(labelRes: Int, value: String): String = text(
        R.string.content_description_field_value,
        text(labelRes),
        value,
    )

    private fun japaneseDate(value: LocalDate): String = value.format(
        DateTimeFormatter.ofPattern(text(R.string.date_pattern_full), Locale.JAPANESE),
    )

    private fun text(resId: Int, vararg args: Any): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(resId, *args)

    companion object {
        private val TODAY = LocalDate.of(2026, 9, 15)
        private val FIXED_CLOCK: Clock = Clock.fixed(
            ZonedDateTime.parse("2026-09-15T12:00:00+09:00").toInstant(),
            ZoneId.of("Asia/Tokyo"),
        )
    }
}

private class TodoEditorTestTodoRepository(
    todo: Todo?,
    private val completedDates: List<LocalDate>,
) : TodoRepository {
    private val todoById = todo?.let { mapOf(it.id to it) }.orEmpty()
    val registrations = mutableListOf<Pair<IncompleteTodoSource, IncompleteTodoRegistration>>()
    var registrationResult: CompletableDeferred<Result<String>>? = null

    override suspend fun registerIncompleteTodo(
        source: IncompleteTodoSource,
        registration: IncompleteTodoRegistration,
    ): Result<String> {
        registrations += source to registration
        return registrationResult?.await() ?: Result.success("re-registered")
    }

    override fun observeOccurrences(selectedDate: LocalDate): Flow<List<TodoOccurrence>> =
        flowOf(emptyList())

    override fun observeTodos(): Flow<List<Todo>> = flowOf(todoById.values.toList())
    override fun observeCompletedDates(todoId: String): Flow<List<LocalDate>> = flowOf(completedDates)
    override suspend fun getTodo(id: String): Todo? = todoById[id]

    override suspend fun saveTodo(
        id: String?,
        title: String,
        description: String,
        categoryId: String?,
        startDate: LocalDate,
        endDate: LocalDate?,
        recurrenceRule: RecurrenceRule,
        dueMinutes: Int?,
        notifications: List<TodoNotification>,
        dueDate: LocalDate?,
        carryOverEnabled: Boolean,
    ): Result<String> = Result.success(id ?: "new")

    override suspend fun setCompleted(
        todoId: String,
        logicalDate: LocalDate,
        completed: Boolean,
        operationId: String,
        scheduledLogicalDate: LocalDate,
    ): Result<Unit> = Result.success(Unit)

    override suspend fun setSkipped(
        todoId: String,
        logicalDate: LocalDate,
        skipped: Boolean,
        operationId: String,
        scheduledLogicalDate: LocalDate,
    ): Result<Unit> = Result.success(Unit)

    override suspend fun archiveTodo(id: String): Result<Unit> = Result.success(Unit)
    override suspend fun restoreTodo(id: String): Result<Unit> = Result.success(Unit)
    override suspend fun deleteTodo(id: String): Result<Unit> = Result.success(Unit)
}

private class TodoEditorTestCategoryRepository(
    categories: List<Category>,
) : CategoryRepository {
    private val state = MutableStateFlow(categories)
    fun replace(categories: List<Category>) {
        state.value = categories
    }

    override fun observeCategories(): Flow<List<Category>> = state
    override suspend fun getCategory(id: String): Category? = state.value.firstOrNull { it.id == id }
    override suspend fun saveCategory(
        id: String?,
        name: String,
        colorIndex: Int,
        iconName: String,
    ): Result<String> = Result.success(id ?: "new-category")

    override suspend fun reorderCategories(orderedIds: List<String>): Result<Unit> = Result.success(Unit)
    override suspend fun deleteCategory(id: String): Result<Unit> = Result.success(Unit)
}

private class TodoEditorTestSettingsRepository : SettingsRepository {
    override val showCompleted: Flow<Boolean> = flowOf(false)
    override val todoListMode: Flow<String> = flowOf("DATE")
    override val dayEndHour: Flow<Int> = flowOf(0)
    override val weekStart: Flow<DayOfWeek> = flowOf(DayOfWeek.MONDAY)
    override val theme: Flow<AppTheme> = flowOf(AppTheme.SYSTEM)
    override val notificationPermissionRequested: Flow<Boolean> = flowOf(false)
    override suspend fun setShowCompleted(value: Boolean) = Unit
    override suspend fun setTodoListMode(value: String) = Unit
    override suspend fun setDayEndHour(value: Int) = Unit
    override suspend fun setWeekStart(value: DayOfWeek) = Unit
    override suspend fun setTheme(value: AppTheme) = Unit
    override suspend fun setNotificationPermissionRequested(value: Boolean) = Unit
}

private class TodoEditorTestNotificationScheduler : NotificationScheduler {
    override val notificationCount: Flow<Int> = flowOf(0)
    override fun systemState() = NotificationSystemState(
        canPostNotifications = true,
        runtimePermissionRelevant = false,
        runtimePermissionGranted = true,
        exactAlarmRelevant = false,
        canScheduleExactAlarms = true,
    )

    override suspend fun reconcileTodo(todoId: String) = Unit
    override suspend fun reconcileAll() = Unit
    override suspend fun cancelTodo(todoId: String) = Unit
}

private class TodoEditorTestHolidayRepository(private val state: HolidaySnapshot = HolidaySnapshot()) : HolidayRepository {
    override val snapshot: Flow<HolidaySnapshot> = flowOf(state)
    override suspend fun currentSnapshot(): HolidaySnapshot = state
    override suspend fun needsRefresh(): Boolean = false
    override suspend fun refresh(): HolidayRefreshResult = HolidayRefreshResult(successful = true)
    override suspend fun pendingNotificationGeneration(): Long? = null
    override suspend fun markNotificationGenerationProcessed(generation: Long) = Unit
    override suspend fun pendingWidgetGeneration(): Long? = null
    override suspend fun markWidgetGenerationProcessed(generation: Long) = Unit
}
