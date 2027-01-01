package com.mochisofts.mata.ui.todolist

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.mochisofts.mata.ui.ads.MataBannerAd
import com.mochisofts.mata.R
import com.mochisofts.mata.core.designsystem.navigation.MataAdaptiveNavigation
import com.mochisofts.mata.core.designsystem.navigation.MataDestination
import com.mochisofts.mata.core.designsystem.navigation.MataNavigationType
import com.mochisofts.mata.core.designsystem.mataClickablePointer
import com.mochisofts.mata.core.designsystem.mataPageKeyScroll
import com.mochisofts.mata.core.designsystem.MataCompletionCheckbox
import com.mochisofts.mata.core.designsystem.MataCardLayout
import com.mochisofts.mata.core.designsystem.MataStatusLabel
import com.mochisofts.mata.core.designsystem.MataStatusType
import com.mochisofts.mata.core.designsystem.MataSnackbarHost
import com.mochisofts.mata.core.designsystem.MataTodoListItem
import com.mochisofts.mata.core.designsystem.categoryIcon
import com.mochisofts.mata.core.designsystem.mataCategoryColor
import com.mochisofts.mata.core.designsystem.mataCardColor
import com.mochisofts.mata.core.designsystem.mataPageColor
import com.mochisofts.mata.core.designsystem.mataColors
import com.mochisofts.mata.core.designsystem.mataDateTextColor
import com.mochisofts.mata.core.designsystem.mataCardSegmentShape
import com.mochisofts.mata.domain.model.Category
import com.mochisofts.mata.domain.model.TodoOccurrence
import com.mochisofts.mata.domain.model.RecurrenceType
import com.mochisofts.mata.domain.model.RecurrenceDayFilter
import com.mochisofts.mata.domain.model.Todo
import com.mochisofts.mata.domain.model.TodoState
import com.mochisofts.mata.domain.model.HolidayYearStatus
import com.mochisofts.mata.ui.common.TodoDetailCategory
import com.mochisofts.mata.ui.common.TodoDetailField
import com.mochisofts.mata.ui.common.TodoDetailFullScreen
import com.mochisofts.mata.ui.common.TodoDetailModalData
import com.mochisofts.mata.ui.common.TodoDetailSection
import com.mochisofts.mata.ui.common.todoNotificationSettingsText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import com.mochisofts.mata.core.designsystem.mataDisplayLocale
import androidx.compose.ui.res.pluralStringResource
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

private data class TodoActionTarget(val id: String, val title: String)

internal const val TODO_DATE_SWIPE_TAG = "todo-list-date-swipe"
internal const val TODO_ROW_MAX_TEXT_LINES = 2
internal val TodoCategoryColorIndexKey = SemanticsPropertyKey<Int>("TodoCategoryColorIndex")
internal val TodoCategoryIconNameKey = SemanticsPropertyKey<String>("TodoCategoryIconName")
internal val TodoDueToneKey = SemanticsPropertyKey<String>("TodoDueTone")
internal val TodoRowContainerColorKey = SemanticsPropertyKey<Long>("TodoRowContainerColor")
private var SemanticsPropertyReceiver.todoCategoryColorIndex by TodoCategoryColorIndexKey
private var SemanticsPropertyReceiver.todoCategoryIconName by TodoCategoryIconNameKey
private var SemanticsPropertyReceiver.todoDueTone by TodoDueToneKey
private var SemanticsPropertyReceiver.todoRowContainerColor by TodoRowContainerColorKey

internal fun todoCategoryHeaderTag(categoryId: String?): String =
    "todo-category-header:${categoryId ?: "uncategorized"}"

internal fun todoOccurrenceRowTag(todoId: String): String = "todo-occurrence-row:$todoId"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    onAddTodo: (LocalDate) -> Unit,
    onEditTodo: (String) -> Unit,
    onDestination: (MataDestination) -> Unit,
    contentReadinessEnabled: Boolean = true,
    onContentReady: () -> Unit = {},
    viewModel: TodoListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val pastIncompleteTodoCount by viewModel.pastIncompleteTodoCount.collectAsStateWithLifecycle()
    val adsRuntimeState by viewModel.adsRuntimeState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current
    val completedMessage = stringResource(R.string.message_todo_completed)
    val skippedMessage = stringResource(R.string.message_todo_skipped)
    var showDatePicker by remember { mutableStateOf(false) }
    var readOnlyOccurrence by remember { mutableStateOf<TodoOccurrence?>(null) }
    var archiveTarget by remember { mutableStateOf<TodoActionTarget?>(null) }
    var deleteTarget by remember { mutableStateOf<TodoActionTarget?>(null) }
    val currentOnContentReady by rememberUpdatedState(onContentReady)

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    LaunchedEffect(state.isLoading, contentReadinessEnabled) {
        if (!state.isLoading && contentReadinessEnabled) {
            withFrameNanos { }
            currentOnContentReady()
        }
    }

    LaunchedEffect(viewModel, resources, completedMessage, skippedMessage) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TodoListEffect.Message -> {
                    snackbarHostState.showSnackbar(resources.getString(effect.messageRes))
                }
                TodoListEffect.Completed -> {
                    snackbarHostState.showSnackbar(completedMessage)
                }
                TodoListEffect.Skipped -> {
                    snackbarHostState.showSnackbar(skippedMessage)
                }
                TodoListEffect.Archived -> {
                    snackbarHostState.showSnackbar(resources.getString(R.string.message_todo_archived))
                }
                TodoListEffect.Deleted -> {
                    snackbarHostState.showSnackbar(resources.getString(R.string.message_todo_deleted))
                }
            }
        }
    }

    MataAdaptiveNavigation(
        selected = MataDestination.TODOS,
        drawerState = drawerState,
        onSelect = onDestination,
    ) { layoutInfo ->
        val pageColor = MaterialTheme.mataPageColor
        Scaffold(
            containerColor = pageColor,
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Text(stringResource(R.string.todo_list_title))
                        },
                        navigationIcon = {
                            if (layoutInfo.navigationType == MataNavigationType.MODAL_DRAWER) {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        Icons.Outlined.Menu,
                                        contentDescription = stringResource(
                                            R.string.content_description_open_menu,
                                        ),
                                    )
                                }
                            }
                        },
                        actions = {
                            TodoListTopBarActions(
                                isToday = state.isToday,
                                showCompleted = state.showCompleted,
                                onToggleCompleted = {
                                    viewModel.setShowCompleted(!state.showCompleted)
                                },
                                onToday = viewModel::selectToday,
                            )
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = pageColor,
                            scrolledContainerColor = pageColor,
                        ),
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            snackbarHost = { MataSnackbarHost(snackbarHostState) },
            floatingActionButton = {
                if (!state.selectedDate.isBefore(LocalDate.now())) {
                    ExtendedFloatingActionButton(
                        onClick = { onAddTodo(state.newTodoDate) },
                        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                        text = { Text(stringResource(R.string.action_add_todo)) },
                    )
                }
            },
            bottomBar = {
                MataBannerAd(
                    runtimeState = adsRuntimeState,
                    isForeground = lifecycleState.isAtLeast(Lifecycle.State.RESUMED),
                    isScreenVisible = true,
                    isImeVisible = imeVisible,
                    hasOverlay = (layoutInfo.navigationType == MataNavigationType.MODAL_DRAWER &&
                        (drawerState.currentValue != DrawerValue.Closed ||
                            drawerState.targetValue != DrawerValue.Closed)) ||
                        showDatePicker ||
                        readOnlyOccurrence != null ||
                        archiveTarget != null ||
                        deleteTarget != null,
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .testTag(TODO_DATE_SWIPE_TAG)
                    .pointerInput(viewModel) {
                        var horizontalDrag = 0f
                        val threshold = 64.dp.toPx()
                        detectHorizontalDragGestures(
                            onDragStart = { horizontalDrag = 0f },
                            onHorizontalDrag = { change, dragAmount ->
                                horizontalDrag += dragAmount
                                change.consume()
                            },
                            onDragEnd = {
                                when {
                                    horizontalDrag >= threshold -> viewModel.selectPreviousDate()
                                    horizontalDrag <= -threshold -> viewModel.selectNextDate()
                                }
                            },
                        )
                    },
            ) {
                DateMode(
                    state = state,
                    pastIncompleteTodoCount = pastIncompleteTodoCount,
                    onOpenIncomplete = { onDestination(MataDestination.INCOMPLETE) },
                    onPrevious = viewModel::selectPreviousDate,
                    onNext = viewModel::selectNextDate,
                    onPickDate = { showDatePicker = true },
                    onComplete = viewModel::complete,
                    onSkip = viewModel::skip,
                    onArchive = { occurrence ->
                        archiveTarget = TodoActionTarget(
                            occurrence.todo.id,
                            occurrence.todo.title,
                        )
                    },
                    onDelete = { occurrence ->
                        deleteTarget = TodoActionTarget(
                            occurrence.todo.id,
                            occurrence.todo.title,
                        )
                    },
                    onOpen = { occurrence ->
                        if (state.selectedDate.isBefore(LocalDate.now())) {
                            readOnlyOccurrence = occurrence
                        } else {
                            onEditTodo(occurrence.todo.id)
                        }
                    },
                    onRetry = viewModel::retryLoad,
                )
            }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.selectedDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli(),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        viewModel.selectDate(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) { DatePicker(pickerState) }
    }

    readOnlyOccurrence?.let { occurrence ->
        TodoDetailFullScreen(
            data = occurrence.detailModalData(),
            onDismiss = { readOnlyOccurrence = null },
            onEdit = {
                readOnlyOccurrence = null
                onEditTodo(occurrence.todo.id)
            },
            onDelete = {
                readOnlyOccurrence = null
                deleteTarget = TodoActionTarget(occurrence.todo.id, occurrence.todo.title)
            },
        )
    }

    archiveTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { archiveTarget = null },
            title = { Text(stringResource(R.string.dialog_archive_todo_title)) },
            text = { Text(stringResource(R.string.dialog_archive_todo_message, target.title)) },
            confirmButton = {
                TextButton(onClick = {
                    archiveTarget = null
                    viewModel.archive(target.id)
                }) { Text(stringResource(R.string.action_archive)) }
            },
            dismissButton = {
                TextButton(onClick = { archiveTarget = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.dialog_delete_todo_title)) },
            text = { Text(stringResource(R.string.dialog_delete_todo_message)) },
            confirmButton = {
                TextButton(onClick = {
                    deleteTarget = null
                    viewModel.delete(target.id)
                }) { Text(stringResource(R.string.action_delete_permanently)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
internal fun TodoListTopBarActions(
    isToday: Boolean,
    showCompleted: Boolean,
    onToggleCompleted: () -> Unit,
    onToday: () -> Unit,
) {
    if (isToday) {
        TextButton(onClick = onToggleCompleted) {
            Text(
                stringResource(
                    if (showCompleted) {
                        R.string.content_description_hide_completed_todos
                    } else {
                        R.string.content_description_show_completed_todos
                    },
                ),
            )
        }
    } else {
        TextButton(onClick = onToday) {
            Text(stringResource(R.string.action_return_to_today))
        }
    }
}

@Composable
private fun HolidayDataStatus(state: TodoListUiState) {
    state.holidayName?.let { name ->
        Text(
            text = stringResource(R.string.holiday_name_format, name),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.mataColors.calendarSundayHoliday,
        )
    }
    val message = when (state.holidayStatus) {
        HolidayYearStatus.AVAILABLE_STALE -> R.string.holiday_data_stale
        HolidayYearStatus.FAILED_WITH_CACHE -> R.string.holiday_data_failed_with_cache
        HolidayYearStatus.FETCHING -> if (state.holidayDataAvailable) {
            R.string.holiday_data_refreshing
        } else {
            R.string.holiday_data_loading
        }
        HolidayYearStatus.UNAVAILABLE -> R.string.holiday_data_unavailable
        HolidayYearStatus.FAILED_WITHOUT_CACHE -> R.string.holiday_data_provisional
        HolidayYearStatus.OUT_OF_RANGE -> if (state.holidayDataAvailable) {
            null
        } else {
            R.string.holiday_data_out_of_range
        }
        HolidayYearStatus.AVAILABLE_CURRENT,
        null,
        -> null
    }
    message?.let { messageRes ->
        Text(
            text = stringResource(messageRes),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            style = MaterialTheme.typography.bodySmall,
            color = if (
                state.holidayStatus == HolidayYearStatus.FAILED_WITHOUT_CACHE ||
                state.holidayStatus == HolidayYearStatus.FAILED_WITH_CACHE
            ) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun DateMode(
    state: TodoListUiState,
    pastIncompleteTodoCount: Int,
    onOpenIncomplete: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPickDate: () -> Unit,
    onComplete: (TodoOccurrence) -> Unit,
    onSkip: (TodoOccurrence) -> Unit,
    onArchive: (TodoOccurrence) -> Unit,
    onDelete: (TodoOccurrence) -> Unit,
    onOpen: (TodoOccurrence) -> Unit,
    onRetry: () -> Unit,
) {
    DailyPlannerHeader(
        selectedDate = state.selectedDate,
        holidayName = state.holidayName,
        isToday = state.isToday,
        completedCount = state.completedCount,
        plannedCount = state.plannedCount,
        onPrevious = onPrevious,
        onNext = onNext,
        onPickDate = onPickDate,
    )
    HolidayDataStatus(state)
    if (state.isToday && pastIncompleteTodoCount > 0) {
        com.mochisofts.mata.core.designsystem.MataSectionCard(
            modifier = Modifier.fillMaxWidth().padding(MataCardLayout.PageContentPadding)
                .testTag("incomplete_home_entry"),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.incomplete_home, pastIncompleteTodoCount), Modifier.weight(1f))
                TextButton(onClick = onOpenIncomplete) { Text(stringResource(R.string.incomplete_open)) }
            }
        }
    }
    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.message_loading))
        }
    } else if (state.hasLoadError) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.todo_list_load_error))
                TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
            }
        }
    } else if (state.groups.isEmpty()) {
        EmptyTodos(
            stringResource(
                if (state.isToday) {
                    R.string.empty_today_todos
                } else {
                    R.string.empty_selected_date_todos
                },
            ),
        )
    } else {
        val listState = rememberLazyListState()
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag(TODO_LIST_CONTENT_TAG)
                .mataPageKeyScroll(listState),
            state = listState,
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                horizontal = MataCardLayout.PageHorizontalPadding,
            ),
        ) {
            state.groups.forEach { group ->
                item(key = "category:${group.category?.id ?: "uncategorized"}") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = mataCardSegmentShape(0, group.occurrences.size + 1),
                        color = MaterialTheme.mataCardColor,
                        tonalElevation = 1.dp,
                    ) {
                        TodoCategoryHeader(group.category)
                    }
                }
                itemsIndexed(
                    items = group.occurrences,
                    key = { _, occurrence -> "${occurrence.todo.id}:${occurrence.logicalDate}" },
                ) { occurrenceIndex, occurrence ->
                    val rowContainerColor = MaterialTheme.mataCardColor
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(todoOccurrenceRowTag(occurrence.todo.id))
                            .semantics {
                                todoRowContainerColor = rowContainerColor.value.toLong()
                            },
                        shape = mataCardSegmentShape(
                            occurrenceIndex + 1,
                            group.occurrences.size + 1,
                        ),
                        color = rowContainerColor,
                        tonalElevation = 1.dp,
                    ) {
                        Column {
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                            )
                            TodoOccurrenceRow(
                                occurrence = occurrence,
                                canComplete = state.isToday,
                                showActions = !state.selectedDate.isBefore(LocalDate.now()),
                                displayLogicalDate = state.isToday &&
                                    occurrence.logicalDate != state.selectedDate,
                                onComplete = onComplete,
                                onSkip = onSkip,
                                onArchive = onArchive,
                                onDelete = onDelete,
                                onOpen = onOpen,
                            )
                        }
                    }
                }
                item(key = "category-space:${group.category?.id ?: "uncategorized"}") {
                    Spacer(Modifier.height(MataCardLayout.CardSpacing))
                }
            }
            item { Spacer(Modifier.height(96.dp)) }
        }
    }
}

internal const val TODO_LIST_CONTENT_TAG = "todo-list-content"

@Composable
private fun DailyPlannerHeader(
    selectedDate: LocalDate,
    holidayName: String?,
    isToday: Boolean,
    completedCount: Int,
    plannedCount: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onPickDate: () -> Unit,
) {
    val progress = if (plannedCount == 0) {
        0f
    } else {
        completedCount.toFloat() / plannedCount
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(MataCardLayout.PageContentPadding),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.mataCardColor,
        tonalElevation = 1.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(onClick = onPrevious) {
                    Icon(
                        Icons.Outlined.ChevronLeft,
                        contentDescription = stringResource(
                            R.string.content_description_previous_day,
                        ),
                    )
                }
                TextButton(onClick = onPickDate) {
                    Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isToday) {
                            stringResource(
                                R.string.todo_list_today_date_format,
                                selectedDate.toDisplayDate(
                                    stringResource(R.string.date_pattern_short),
                                ),
                            )
                        } else {
                            selectedDate.toDisplayDate(
                                stringResource(R.string.date_pattern_short),
                            )
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = mataDateTextColor(
                            dayOfWeek = selectedDate.dayOfWeek,
                            isHoliday = holidayName != null,
                            backgroundColor = MaterialTheme.mataCardColor,
                        ),
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(
                        Icons.Outlined.ChevronRight,
                        contentDescription = stringResource(
                            R.string.content_description_next_day,
                        ),
                    )
                }
            }
            Text(
                text = stringResource(
                    R.string.todo_list_daily_progress_format,
                    completedCount,
                    plannedCount,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .padding(horizontal = 8.dp)
                    .clip(RoundedCornerShape(50)),
            )
        }
    }
}

@Composable
private fun TodoCategoryHeader(
    category: Category?,
) {
    val name = category?.name ?: stringResource(R.string.label_uncategorized)
    val color = mataCategoryColor(category?.colorIndex)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(todoCategoryHeaderTag(category?.id))
            .semantics {
                heading()
                todoCategoryColorIndex = category?.colorIndex ?: -1
                todoCategoryIconName = category?.iconName ?: "CategoryOff"
            }
            .padding(start = 16.dp, top = 14.dp, end = 16.dp, bottom = 8.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomEnd = 12.dp,
                bottomStart = 3.dp,
            ),
            color = color.copy(alpha = 0.14f),
            contentColor = color,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = categoryIcon(category?.iconName ?: "CategoryOff"),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = name,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TodoOccurrenceRow(
    occurrence: TodoOccurrence,
    canComplete: Boolean,
    showActions: Boolean,
    displayLogicalDate: Boolean = false,
    onComplete: (TodoOccurrence) -> Unit,
    onSkip: (TodoOccurrence) -> Unit,
    onArchive: (TodoOccurrence) -> Unit,
    onDelete: (TodoOccurrence) -> Unit,
    onOpen: (TodoOccurrence) -> Unit,
) {
    val completed = occurrence.state == TodoState.COMPLETED
    val showCompletionControl = canComplete || occurrence.state != TodoState.PENDING
    val occurrenceState = stringResource(occurrence.state.labelRes())
    MataTodoListItem(
        headlineContent = {
            Text(
                text = occurrence.todo.title,
                maxLines = TODO_ROW_MAX_TEXT_LINES,
                overflow = TextOverflow.Ellipsis,
                textDecoration = if (completed) TextDecoration.LineThrough else null,
            )
        },
        supportingContent = {
            Column {
                if (occurrence.todo.description.isNotBlank()) {
                    Text(
                        occurrence.todo.description,
                        maxLines = TODO_ROW_MAX_TEXT_LINES,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                occurrence.progress?.let { progress ->
                    Text(
                        stringResource(
                            R.string.todo_recurrence_progress_format,
                            progress.completedCount,
                            progress.period.requiredCount,
                        ),
                    )
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    if (displayLogicalDate) {
                        Text(
                            occurrence.logicalDate.toDisplayDate(
                                stringResource(R.string.date_pattern_short),
                            ),
                        )
                    }
                    if (occurrence.effectiveDueDate != occurrence.scheduledLogicalDate) {
                        Text(
                            stringResource(
                                R.string.todo_due_date_format,
                                occurrence.effectiveDueDate.toDisplayDate(
                                    stringResource(R.string.date_pattern_short),
                                ),
                            ),
                        )
                    }
                    occurrence.todo.dueMinutes?.let { minutes ->
                        val isOverdue = occurrence.isOverdue &&
                            occurrence.state == TodoState.PENDING
                        Text(
                            stringResource(
                                R.string.todo_due_time_format,
                                minutes / 60,
                                minutes % 60,
                            ),
                            modifier = Modifier.semantics {
                                todoDueTone = if (isOverdue) "ERROR" else "DEFAULT"
                            },
                            color = if (isOverdue) {
                                MaterialTheme.colorScheme.error
                            } else {
                                androidx.compose.ui.graphics.Color.Unspecified
                            },
                        )
                    } ?: Text(stringResource(R.string.todo_due_none))
                    if (occurrence.isCarryOver) {
                        MataStatusLabel(
                            text = stringResource(
                                R.string.todo_carry_over_format,
                                occurrence.scheduledLogicalDate.toDisplayDate(
                                    stringResource(R.string.date_pattern_short),
                                ),
                            ),
                            icon = Icons.Outlined.ErrorOutline,
                            type = MataStatusType.NEUTRAL,
                        )
                    }
                    if (occurrence.isOverdue && occurrence.state == TodoState.PENDING) {
                        MataStatusLabel(
                            text = stringResource(R.string.todo_overdue),
                            icon = Icons.Outlined.ErrorOutline,
                            type = MataStatusType.ERROR,
                        )
                    } else when (occurrence.state) {
                        TodoState.COMPLETED -> MataStatusLabel(
                            text = stringResource(R.string.label_completed),
                            icon = Icons.Outlined.CheckCircle,
                            type = MataStatusType.SUCCESS,
                        )
                        TodoState.SKIPPED -> MataStatusLabel(
                            text = stringResource(R.string.label_skipped),
                            icon = Icons.Outlined.SkipNext,
                            type = MataStatusType.NEUTRAL,
                        )
                        TodoState.MISSED -> MataStatusLabel(
                            text = stringResource(R.string.label_missed),
                            icon = Icons.Outlined.ErrorOutline,
                            type = MataStatusType.ERROR,
                        )
                        TodoState.PENDING -> Unit
                    }
                }
            }
        },
        leadingContent = {
            if (showCompletionControl) {
                MataCompletionCheckbox(
                    checked = completed,
                    onCheckedChange = if (canComplete && !completed) {
                        { checked -> if (checked) onComplete(occurrence) }
                    } else null,
                )
            }
        },
        trailingContent = if (showActions) {
            {
                TodoActionMenu(
                    canSkip = canComplete && occurrence.state == TodoState.PENDING,
                    onSkip = { onSkip(occurrence) },
                    onArchive = { onArchive(occurrence) },
                    onDelete = { onDelete(occurrence) },
                )
            }
        } else {
            null
        },
        reserveLeadingSpace = true,
        reserveTrailingSpace = true,
        modifier = Modifier
            .semantics { stateDescription = occurrenceState }
            .mataClickablePointer()
            .clickable { onOpen(occurrence) },
    )
}

@Composable
private fun TodoActionMenu(
    canSkip: Boolean,
    onSkip: (() -> Unit)?,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(
                Icons.Outlined.MoreVert,
                contentDescription = stringResource(R.string.content_description_todo_actions),
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (canSkip && onSkip != null) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.action_skip)) },
                    onClick = { expanded = false; onSkip() },
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_archive)) },
                onClick = { expanded = false; onArchive() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_delete)) },
                onClick = { expanded = false; onDelete() },
            )
        }
    }
}

@Composable
private fun EmptyTodos(message: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun LocalDate.toDisplayDate(pattern: String): String =
    format(DateTimeFormatter.ofPattern(pattern, mataDisplayLocale()))

@Composable
private fun TodoOccurrence.detailModalData(): TodoDetailModalData = TodoDetailModalData(
    title = todo.title,
    description = todo.description,
    category = TodoDetailCategory(
        name = category?.name ?: stringResource(R.string.label_uncategorized),
        iconName = category?.iconName,
        colorIndex = category?.colorIndex,
    ),
    sections = listOf(
        TodoDetailSection(
            title = stringResource(R.string.todo_editor_section_schedule),
            fields = listOf(
                TodoDetailField(
                    label = stringResource(R.string.todo_editor_execution_date_label),
                    value = scheduledLogicalDate.toDisplayDate(
                        stringResource(R.string.date_pattern_plain),
                    ),
                ),
                TodoDetailField(
                    label = stringResource(R.string.todo_editor_due_date_label),
                    value = effectiveDueDate.toDisplayDate(stringResource(R.string.date_pattern_plain)),
                ),
                TodoDetailField(
                    label = stringResource(R.string.calendar_history_due),
                    value = todo.dueMinutes?.let { minutes ->
                        stringResource(R.string.time_format, minutes / 60, minutes % 60)
                    } ?: stringResource(R.string.label_not_set),
                ),
                TodoDetailField(
                    label = stringResource(R.string.calendar_history_recurrence),
                    value = recurrenceSummary(todo),
                ),
                TodoDetailField(
                    label = stringResource(R.string.todo_editor_carry_over_label),
                    value = stringResource(
                        if (todo.carryOverEnabled) R.string.label_enabled else R.string.label_disabled,
                    ),
                ),
            ),
        ),
        TodoDetailSection(
            title = stringResource(R.string.todo_editor_section_notification),
            fields = listOf(
                TodoDetailField(
                    label = stringResource(R.string.calendar_history_notifications),
                    value = todoNotificationSettingsText(todo.notifications),
                ),
            ),
        ),
        TodoDetailSection(
            title = stringResource(R.string.archive_section_history),
            fields = listOf(
                TodoDetailField(
                    label = stringResource(R.string.calendar_history_logical_date),
                    value = logicalDate.toDisplayDate(stringResource(R.string.date_pattern_plain)),
                ),
                TodoDetailField(
                    label = stringResource(R.string.calendar_history_state),
                    value = stringResource(state.labelRes()),
                ),
            ),
        ),
    ),
)

@Composable
internal fun recurrenceSummary(todo: Todo): String = when (todo.recurrenceType) {
    RecurrenceType.ONCE -> todo.startDate.toDisplayDate(stringResource(R.string.date_pattern_short))
    RecurrenceType.DAILY -> stringResource(R.string.label_daily)
    RecurrenceType.WEEKDAYS -> stringResource(R.string.label_weekdays)
    RecurrenceType.SELECTED_WEEKDAYS -> when (todo.recurrenceRule.dayFilter) {
        RecurrenceDayFilter.WEEKDAYS -> stringResource(R.string.label_weekdays)
        RecurrenceDayFilter.WEEKENDS_HOLIDAYS ->
            stringResource(R.string.todo_editor_day_filter_weekends_holidays)
        else -> stringResource(R.string.label_selected_weekdays)
    }
    RecurrenceType.MONTHLY_DAY -> stringResource(
        R.string.todo_recurrence_monthly_day_format,
        todo.recurrenceRule.monthlyDay ?: 1,
    )
    RecurrenceType.MONTHLY_NTH_WEEKDAYS -> stringResource(R.string.label_monthly_nth_weekdays)
    RecurrenceType.MONTH_END -> stringResource(R.string.label_month_end)
    RecurrenceType.EVERY_N_DAYS -> pluralStringResource(
        R.plurals.recurrence_interval_days,
        todo.recurrenceRule.intervalDays ?: 1,
        todo.recurrenceRule.intervalDays ?: 1,
    )
    RecurrenceType.AFTER_COMPLETION_DAYS -> pluralStringResource(
        R.plurals.recurrence_completion_days,
        todo.recurrenceRule.intervalDays ?: 1,
        todo.recurrenceRule.intervalDays ?: 1,
    )
    RecurrenceType.WEEKLY_COUNT -> {
        val period = stringResource(
            R.string.todo_recurrence_weekly_interval_count_format,
            todo.recurrenceRule.periodWeeks,
            todo.recurrenceRule.requiredCount ?: 1,
        )
        val filter = when (todo.recurrenceRule.dayFilter) {
            RecurrenceDayFilter.ALL -> null
            RecurrenceDayFilter.WEEKDAYS -> stringResource(R.string.label_weekdays)
            RecurrenceDayFilter.WEEKENDS_HOLIDAYS ->
                stringResource(R.string.todo_editor_day_filter_weekends_holidays)
            RecurrenceDayFilter.CUSTOM -> stringResource(R.string.label_selected_weekdays)
        }
        filter?.let {
            stringResource(R.string.todo_recurrence_with_day_filter_format, period, it)
        } ?: period
    }
    RecurrenceType.MONTHLY_COUNT -> stringResource(
        R.string.todo_recurrence_monthly_count_format,
        todo.recurrenceRule.requiredCount ?: 1,
    )
}

@StringRes
internal fun TodoState.labelRes(): Int = when (this) {
    TodoState.PENDING -> R.string.label_pending
    TodoState.COMPLETED -> R.string.label_completed
    TodoState.SKIPPED -> R.string.label_skipped
    TodoState.MISSED -> R.string.label_missed
}
