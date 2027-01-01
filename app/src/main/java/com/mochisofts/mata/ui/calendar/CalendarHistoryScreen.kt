package com.mochisofts.mata.ui.calendar

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mochisofts.mata.R
import com.mochisofts.mata.core.designsystem.navigation.MataAdaptiveLayoutInfo
import com.mochisofts.mata.core.designsystem.navigation.MataAdaptiveNavigation
import com.mochisofts.mata.core.designsystem.navigation.MataDestination
import com.mochisofts.mata.core.designsystem.navigation.MataNavigationType
import com.mochisofts.mata.core.designsystem.categoryIcon
import com.mochisofts.mata.core.designsystem.mataCategoryColor
import com.mochisofts.mata.core.designsystem.mataClickablePointer
import com.mochisofts.mata.core.designsystem.MataCompletionCheckbox
import com.mochisofts.mata.core.designsystem.MataCardLayout
import com.mochisofts.mata.core.designsystem.MataSectionCard
import com.mochisofts.mata.core.designsystem.MataTodoListItem
import com.mochisofts.mata.core.designsystem.MataSnackbarHost
import com.mochisofts.mata.core.designsystem.mataColors
import com.mochisofts.mata.core.designsystem.mataPageKeyScroll
import com.mochisofts.mata.core.designsystem.mataCardColor
import com.mochisofts.mata.core.designsystem.mataPageColor
import com.mochisofts.mata.core.designsystem.mataDateTextColor
import com.mochisofts.mata.domain.model.HistoryActionUndoToken
import com.mochisofts.mata.domain.model.HistoryDayState
import com.mochisofts.mata.domain.model.HistoryDaySummary
import com.mochisofts.mata.domain.model.HistoryEntry
import com.mochisofts.mata.domain.model.HistoryTodoSnapshot
import com.mochisofts.mata.domain.model.PeriodHistoryEntry
import com.mochisofts.mata.domain.model.RecurrenceType
import com.mochisofts.mata.domain.model.TodoState
import com.mochisofts.mata.ui.common.TodoDetailCategory
import com.mochisofts.mata.ui.common.TodoDetailField
import com.mochisofts.mata.ui.common.TodoDetailFullScreen
import com.mochisofts.mata.ui.common.TodoDetailModalData
import com.mochisofts.mata.ui.common.TodoDetailSection
import com.mochisofts.mata.ui.common.todoNotificationSettingsText
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import com.mochisofts.mata.core.designsystem.mataDisplayLocale
import androidx.compose.ui.res.pluralStringResource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

internal sealed interface HistoryDialogItem {
    data class Execution(val value: HistoryEntry) : HistoryDialogItem
    data class Period(val value: PeriodHistoryEntry) : HistoryDialogItem
}

private fun HistoryEntry.dialogKey(): String =
    "execution:${id ?: "$todoId:$logicalDate:${state.name}"}"

private fun PeriodHistoryEntry.dialogKey(): String = "period:$id"

private fun CalendarHistoryUiState.findDialogItem(key: String?): HistoryDialogItem? {
    if (key == null) return null
    day?.entries?.firstOrNull { it.dialogKey() == key }?.let {
        return HistoryDialogItem.Execution(it)
    }
    day?.periodResults?.firstOrNull { it.dialogKey() == key }?.let {
        return HistoryDialogItem.Period(it)
    }
    return null
}

internal data class CalendarPaneWidths(
    val leftDp: Float,
    val rightDp: Float,
)

internal fun calendarPaneWidths(availableWidthDp: Float): CalendarPaneWidths {
    require(availableWidthDp >= 736f)
    val paneSpacingDp = 24f
    val contentWidthDp = availableWidthDp - paneSpacingDp
    val leftDp = (contentWidthDp * 0.4f).coerceIn(360f, 480f)
    return CalendarPaneWidths(
        leftDp = leftDp,
        rightDp = contentWidthDp - leftDp,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarHistoryScreen(
    onDestination: (MataDestination) -> Unit,
    viewModel: CalendarHistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showMonthPicker by rememberSaveable { mutableStateOf(false) }
    var dialogItemKey by rememberSaveable { mutableStateOf<String?>(null) }
    val dialogItem = state.findDialogItem(dialogItemKey)
    val historyListState = rememberLazyListState()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    CalendarHistoryEffectHandler(
        effects = viewModel.effects,
        snackbarHostState = snackbarHostState,
        onRestoreAction = viewModel::restoreAction,
    )

    MataAdaptiveNavigation(
        selected = MataDestination.CALENDAR,
        drawerState = drawerState,
        onSelect = onDestination,
    ) { layoutInfo ->
        val pageColor = MaterialTheme.mataPageColor
        Scaffold(
            containerColor = pageColor,
            topBar = {
                Column {
                    TopAppBar(
                        title = { Text(stringResource(R.string.calendar_history_title)) },
                        navigationIcon = {
                            if (layoutInfo.navigationType == MataNavigationType.MODAL_DRAWER) {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        Icons.Outlined.Menu,
                                        contentDescription = stringResource(R.string.content_description_open_menu),
                                    )
                                }
                            }
                        },
                        actions = {
                            if (state.displayedMonth != YearMonth.from(state.today)) {
                                TextButton(onClick = viewModel::selectToday) {
                                    Text(stringResource(R.string.label_today))
                                }
                            }
                        },
                        colors = androidx.compose.material3.TopAppBarDefaults.topAppBarColors(
                            containerColor = pageColor,
                            scrolledContainerColor = pageColor,
                        ),
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            },
            snackbarHost = { MataSnackbarHost(snackbarHostState) },
        ) { padding ->
            CalendarHistoryBody(
                state = state,
                layoutInfo = layoutInfo,
                historyListState = historyListState,
                onPreviousMonth = viewModel::showPreviousMonth,
                onNextMonth = viewModel::showNextMonth,
                onSelectMonth = { showMonthPicker = true },
                onSelectDate = viewModel::selectDate,
                onRetry = viewModel::refresh,
                onEntryClick = { dialogItemKey = it.dialogKey() },
                onPeriodClick = { dialogItemKey = it.dialogKey() },
                onUndoAction = viewModel::undoAction,
                modifier = Modifier.fillMaxSize().padding(padding),
            )
        }
    }

    if (showMonthPicker) {
        MonthPickerDialog(
            displayedMonth = state.displayedMonth,
            today = state.today,
            onSelect = { viewModel.selectMonth(it); showMonthPicker = false },
            onDismiss = { showMonthPicker = false },
        )
    }
    dialogItem?.let { item ->
        TodoDetailFullScreen(
            data = item.detailModalData(),
            onDismiss = { dialogItemKey = null },
        )
    }
}

@Composable
internal fun CalendarHistoryBody(
    state: CalendarHistoryUiState,
    layoutInfo: MataAdaptiveLayoutInfo,
    historyListState: LazyListState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onRetry: () -> Unit,
    onEntryClick: (HistoryEntry) -> Unit,
    onPeriodClick: (PeriodHistoryEntry) -> Unit,
    onUndoAction: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (layoutInfo.useTwoPane) {
        BoxWithConstraints(
            modifier = modifier.padding(horizontal = layoutInfo.outerMarginDp.dp),
        ) {
            val paneSpacing = (layoutInfo.twoPaneHinge?.gapDp ?: 24f).dp
            val paneWidths = layoutInfo.twoPaneHinge?.let { hinge ->
                CalendarPaneWidths(
                    leftDp = hinge.startPaneWidthDp,
                    rightDp = hinge.endPaneWidthDp,
                )
            } ?: calendarPaneWidths(maxWidth.value)
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(paneSpacing),
            ) {
                CalendarMonthPane(
                    state = state,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onSelectMonth = onSelectMonth,
                    onSelectDate = onSelectDate,
                    onRetry = onRetry,
                    modifier = Modifier.width(paneWidths.leftDp.dp),
                )
                DayHistoryArea(
                    state = state,
                    onRetry = onRetry,
                    onEntryClick = onEntryClick,
                    onPeriodClick = onPeriodClick,
                    onUndoAction = onUndoAction,
                    listState = historyListState,
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                )
            }
        }
    } else {
        Column(modifier = modifier) {
            CalendarMonthPane(
                state = state,
                onPreviousMonth = onPreviousMonth,
                onNextMonth = onNextMonth,
                onSelectMonth = onSelectMonth,
                onSelectDate = onSelectDate,
                onRetry = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = MataCardLayout.PageHorizontalPadding,
                        vertical = MataCardLayout.PageVerticalPadding,
                    ),
            )
            DayHistoryArea(
                state = state,
                onRetry = onRetry,
                onEntryClick = onEntryClick,
                onPeriodClick = onPeriodClick,
                onUndoAction = onUndoAction,
                listState = historyListState,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CalendarMonthPane(
    state: CalendarHistoryUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectMonth: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.mataCardColor,
        tonalElevation = 1.dp,
    ) {
        Column(Modifier.padding(horizontal = 6.dp)) {
            MonthControls(
                state = state,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                onSelectMonth = onSelectMonth,
            )
            WeekdayHeader(state.weekStart)
            when {
                state.isMonthLoading -> Box(
                    Modifier.fillMaxWidth().heightIn(min = 288.dp),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator() }
                state.monthErrorRes != null -> ErrorArea(
                    messageRes = requireNotNull(state.monthErrorRes),
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 288.dp),
                )
                else -> MonthGrid(state, onSelectDate, onPreviousMonth, onNextMonth)
            }
        }
    }
}

@Composable
internal fun MonthControls(
    state: CalendarHistoryUiState,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSelectMonth: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(horizontal = 8.dp).focusGroup(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        IconButton(onClick = onPrevious) {
            Icon(Icons.Outlined.ChevronLeft, stringResource(R.string.calendar_history_previous_month))
        }
        TextButton(onClick = onSelectMonth) {
            Icon(Icons.Outlined.CalendarMonth, contentDescription = null)
            Text(
                state.displayedMonth.format(
                    DateTimeFormatter.ofPattern(stringResource(R.string.year_month_pattern), mataDisplayLocale()),
                ),
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        IconButton(
            onClick = onNext,
            enabled = state.displayedMonth < YearMonth.from(state.today),
        ) {
            Icon(Icons.Outlined.ChevronRight, stringResource(R.string.calendar_history_next_month))
        }
    }
}

@Composable
private fun WeekdayHeader(weekStart: DayOfWeek) {
    Row(Modifier.fillMaxWidth()) {
        calendarWeekdays(weekStart).forEach { day ->
            Text(
                text = weekdayShortLabel(day),
                color = mataDateTextColor(
                    dayOfWeek = day,
                    backgroundColor = MaterialTheme.mataCardColor,
                ),
                style = MaterialTheme.typography.labelMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.weight(1f).padding(vertical = 2.dp),
            )
        }
    }
}

internal fun calendarWeekdays(weekStart: DayOfWeek): List<DayOfWeek> =
    (0..6).map { offset -> DayOfWeek.of((weekStart.value - 1 + offset) % 7 + 1) }

@Composable
internal fun MonthGrid(
    state: CalendarHistoryUiState,
    onSelectDate: (LocalDate) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var dragAmount by remember { mutableFloatStateOf(0f) }
    Column(
        modifier
            .fillMaxWidth()
            .focusGroup()
            .pointerInput(state.displayedMonth) {
                detectHorizontalDragGestures(
                    onDragStart = { dragAmount = 0f },
                    onHorizontalDrag = { _, amount -> dragAmount += amount },
                    onDragEnd = {
                        if (dragAmount > 80f) onPrevious()
                        if (dragAmount < -80f && state.displayedMonth < YearMonth.from(state.today)) {
                            onNext()
                        }
                        dragAmount = 0f
                    },
                )
            },
    ) {
        state.gridDates.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { date ->
                    CalendarDayCell(
                        date = date,
                        displayedMonth = state.displayedMonth,
                        selectedDate = state.selectedDate,
                        today = state.today,
                        summary = state.month.summaries[date],
                        holidayName = state.holidayNamesByDate[date],
                        onClick = { onSelectDate(date) },
                        modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    summary: HistoryDaySummary?,
    holidayName: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = !date.isAfter(today)
    val selected = date == selectedDate
    val current = date == today
    val inMonth = YearMonth.from(date) == displayedMonth
    val stateLabel = summary?.state?.label()
    val semanticsLabel = buildString {
        append(
            date.format(
                DateTimeFormatter.ofPattern(
                    stringResource(R.string.date_pattern_full),
                    mataDisplayLocale(),
                ),
            ),
        )
        if (selected) append(stringResource(R.string.calendar_history_selected_suffix))
        if (current) append(stringResource(R.string.calendar_history_today_suffix))
        holidayName?.let { append(" ").append(stringResource(R.string.holiday_name_format, it)) }
        summary?.let {
            if (it.plannedCount > 0) append(
                stringResource(
                    R.string.calendar_history_cell_count_semantics,
                    it.completedCount,
                    it.plannedCount,
                ),
            )
            stateLabel?.let(::append)
            if (it.hasAchievedPeriod) append(stringResource(R.string.calendar_history_period_achieved))
            if (it.hasUnachievedPeriod) append(stringResource(R.string.calendar_history_period_unachieved))
        }
    }
    val background = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val textColor = mataDateTextColor(
        dayOfWeek = date.dayOfWeek,
        isHoliday = holidayName != null,
        defaultColor = calendarDayTextColor(selected, MaterialTheme.colorScheme),
        backgroundColor = if (selected) background else MaterialTheme.mataCardColor,
    )
    val borderColor = if (current) MaterialTheme.colorScheme.primary else Color.Transparent
    Column(
        modifier
            .padding(2.dp)
            .border(if (current) 1.5.dp else 0.dp, borderColor, CircleShape)
            .background(background, CircleShape)
            .alpha(calendarDayAlpha(inMonth = inMonth, enabled = enabled))
            .semantics {
                contentDescription = semanticsLabel
                this.selected = selected
                if (!enabled) disabled()
            }
            .mataClickablePointer(enabled)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(3.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            date.dayOfMonth.toString(),
            color = textColor,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected || current) FontWeight.Bold else FontWeight.Normal,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            summary?.state?.let { HistoryStateIcon(it, Modifier.size(13.dp)) }
            if (summary?.hasAchievedPeriod == true) {
                Icon(
                    Icons.Filled.CheckCircle,
                    null,
                    Modifier.size(10.dp),
                    tint = MaterialTheme.mataColors.statusSuccess,
                )
            }
            if (summary?.hasUnachievedPeriod == true) {
                Icon(Icons.Filled.Error, null, Modifier.size(10.dp), tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

internal fun calendarDayTextColor(selected: Boolean, colorScheme: ColorScheme): Color =
    if (selected) colorScheme.onPrimaryContainer else Color.Unspecified

internal fun calendarDayAlpha(inMonth: Boolean, enabled: Boolean): Float =
    if (inMonth && enabled) 1f else 0.48f

@Composable
private fun DayHistoryArea(
    state: CalendarHistoryUiState,
    onRetry: () -> Unit,
    onEntryClick: (HistoryEntry) -> Unit,
    onPeriodClick: (PeriodHistoryEntry) -> Unit,
    onUndoAction: (String) -> Unit,
    listState: LazyListState,
    modifier: Modifier = Modifier,
) {
    when {
        state.isDayLoading -> Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        state.dayErrorRes != null -> ErrorArea(state.dayErrorRes, onRetry, modifier)
        state.day == null -> Unit
        else -> {
            val day = requireNotNull(state.day)
            LazyColumn(
                modifier = modifier.fillMaxWidth().mataPageKeyScroll(listState),
                state = listState,
                contentPadding = PaddingValues(bottom = MataCardLayout.PageVerticalPadding),
                verticalArrangement = Arrangement.spacedBy(MataCardLayout.CardSpacing),
            ) {
                item {
                    DaySummaryHeader(day, holidayName = state.holidayNamesByDate[day.date])
                }
                item(key = "history-card:${day.date}") {
                    DayHistoryCard(
                        day = day,
                        busyExecutionId = state.busyExecutionId,
                        onEntryClick = onEntryClick,
                        onPeriodClick = onPeriodClick,
                        onUndoAction = onUndoAction,
                    )
                }
            }
        }
    }
}

@Composable
internal fun DayHistoryCard(
    day: com.mochisofts.mata.domain.model.HistoryDay,
    busyExecutionId: String?,
    onEntryClick: (HistoryEntry) -> Unit,
    onPeriodClick: (PeriodHistoryEntry) -> Unit,
    onUndoAction: (String) -> Unit,
) {
    MataSectionCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MataCardLayout.PageHorizontalPadding),
        contentPadding = PaddingValues(vertical = 8.dp),
    ) {
        Column {
            val unfinished = day.entries.filter {
                it.state == TodoState.MISSED || it.state == TodoState.PENDING
            }
            HistorySectionContent(
                titleRes = R.string.label_unfinished,
                entries = unfinished,
                onEntryClick = onEntryClick,
                onUndoAction = onUndoAction,
                busyExecutionId = busyExecutionId,
            )
            HistorySectionContent(
                titleRes = R.string.label_skipped,
                entries = day.entries.filter { it.state == TodoState.SKIPPED },
                onEntryClick = onEntryClick,
                onUndoAction = onUndoAction,
                busyExecutionId = busyExecutionId,
            )
            HistorySectionContent(
                titleRes = R.string.label_completed,
                entries = day.entries.filter { it.state == TodoState.COMPLETED },
                onEntryClick = onEntryClick,
                onUndoAction = onUndoAction,
                busyExecutionId = busyExecutionId,
            )
            if (day.periodResults.isNotEmpty()) {
                SectionTitle(stringResource(R.string.calendar_history_period_results))
                day.periodResults.forEachIndexed { index, period ->
                    if (index > 0) PlannerRowDivider()
                    PeriodResultRow(period, onPeriodClick)
                }
            }
            if (day.entries.isEmpty() && day.periodResults.isEmpty()) {
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 160.dp).padding(32.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(stringResource(R.string.calendar_history_empty_day)) }
            }
        }
    }
}

@Composable
private fun HistorySectionContent(
    @androidx.annotation.StringRes titleRes: Int,
    entries: List<HistoryEntry>,
    onEntryClick: (HistoryEntry) -> Unit,
    onUndoAction: (String) -> Unit,
    busyExecutionId: String?,
) {
    if (entries.isEmpty()) return
    SectionTitle(stringResource(titleRes))
    entries.forEachIndexed { index, entry ->
        if (index > 0) PlannerRowDivider()
        HistoryEntryRow(entry, busyExecutionId, onEntryClick, onUndoAction)
    }
}

@Composable
internal fun DaySummaryHeader(
    day: com.mochisofts.mata.domain.model.HistoryDay,
    holidayName: String? = null,
) {
    val progress = if (day.summary.plannedCount == 0) {
        0f
    } else {
        day.summary.completedCount.toFloat() / day.summary.plannedCount
    }.coerceIn(0f, 1f)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MataCardLayout.PageHorizontalPadding),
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
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    day.date.format(
                        DateTimeFormatter.ofPattern(
                            stringResource(R.string.date_pattern_full),
                            mataDisplayLocale(),
                        ),
                    ),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleSmall,
                    color = mataDateTextColor(
                        dayOfWeek = day.date.dayOfWeek,
                        isHoliday = holidayName != null,
                        backgroundColor = MaterialTheme.mataCardColor,
                    ),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                day.summary.state?.let { state ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HistoryStateIcon(state, Modifier.size(16.dp))
                        Text(
                            state.label(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
            if (day.summary.plannedCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 7.dp)
                            .clip(RoundedCornerShape(50)),
                    )
                    Text(
                        stringResource(
                            R.string.calendar_history_day_count,
                            day.summary.completedCount,
                            day.summary.plannedCount,
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics { heading() }
            .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 4.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 12.dp,
                topEnd = 12.dp,
                bottomEnd = 12.dp,
                bottomStart = 3.dp,
            ),
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
            contentColor = MaterialTheme.colorScheme.primary,
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun PlannerRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
    )
}

@Composable
internal fun HistoryEntryRow(
    entry: HistoryEntry,
    busyExecutionId: String?,
    onClick: (HistoryEntry) -> Unit,
    onUndoAction: (String) -> Unit,
) {
    MataTodoListItem(
        headlineContent = {
            Text(entry.snapshot.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Column {
                if (entry.snapshot.description.isNotBlank()) {
                    Text(entry.snapshot.description, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text(historyEntrySupportingText(entry))
                historyEntryScheduleText(entry)?.let { Text(it) }
                entry.actedAt?.let {
                    Text(
                        stringResource(
                            R.string.calendar_history_action_time,
                            formatEpochMillis(it),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        },
        leadingContent = {
            when {
                entry.canUndoAction && entry.id != null && entry.state == TodoState.COMPLETED -> {
                    MataCompletionCheckbox(
                        checked = true,
                        enabled = busyExecutionId == null,
                        onCheckedChange = { checked -> if (!checked) onUndoAction(entry.id) },
                    )
                }
                entry.canUndoAction && entry.id != null && entry.state == TodoState.SKIPPED -> {
                    IconButton(
                        onClick = { onUndoAction(entry.id) },
                        enabled = busyExecutionId == null,
                    ) {
                        Icon(
                            Icons.Outlined.Restore,
                            contentDescription = stringResource(R.string.content_description_undo_skip),
                        )
                    }
                }
                else -> HistoryEntryIcon(entry.state)
            }
        },
        trailingContent = { CategorySnapshotIcon(entry.snapshot) },
        modifier = Modifier.mataClickablePointer().clickable { onClick(entry) },
    )
}

@Composable
internal fun PeriodResultRow(entry: PeriodHistoryEntry, onClick: (PeriodHistoryEntry) -> Unit) {
    MataTodoListItem(
        headlineContent = {
            Text(entry.snapshot.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Text(
                stringResource(
                    if (entry.periodType == RecurrenceType.WEEKLY_COUNT) {
                        R.string.calendar_history_weekly_period_format
                    } else {
                        R.string.calendar_history_monthly_period_format
                    },
                    entry.completedCount,
                    entry.requiredCount,
                    stringResource(
                        if (entry.achieved) R.string.label_achieved else R.string.label_unachieved,
                    ),
                ),
            )
            Text(
                stringResource(
                    R.string.calendar_history_period_range,
                    entry.periodStart.toShortDate(),
                    entry.periodEnd.toShortDate(),
                ),
            )
        },
        leadingContent = {
            Icon(
                if (entry.achieved) Icons.Filled.CheckCircle else Icons.Filled.Error,
                contentDescription = stringResource(
                    if (entry.achieved) R.string.label_achieved else R.string.label_unachieved,
                ),
                tint = if (entry.achieved) {
                    MaterialTheme.mataColors.statusSuccess
                } else {
                    MaterialTheme.colorScheme.error
                },
            )
        },
        trailingContent = { CategorySnapshotIcon(entry.snapshot) },
        modifier = Modifier.mataClickablePointer().clickable { onClick(entry) },
    )
}

@Composable
private fun CategorySnapshotIcon(snapshot: HistoryTodoSnapshot) {
    val color = mataCategoryColor(snapshot.categoryColorIndex)
    Box(
        Modifier.size(32.dp).background(color.copy(alpha = 0.16f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            categoryIcon(snapshot.categoryIconName ?: "CategoryOff"),
            contentDescription = snapshot.categoryName ?: stringResource(R.string.label_uncategorized),
            tint = color,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun HistoryEntryIcon(state: TodoState) {
    val icon = when (state) {
        TodoState.PENDING -> Icons.Outlined.ErrorOutline
        TodoState.MISSED -> Icons.Outlined.Close
        TodoState.SKIPPED -> Icons.Outlined.SkipNext
        TodoState.COMPLETED -> Icons.Outlined.CheckCircle
    }
    Icon(icon, contentDescription = state.label())
}

@Composable
private fun HistoryStateIcon(state: HistoryDayState, modifier: Modifier = Modifier) {
    val icon = when (state) {
        HistoryDayState.IN_PROGRESS -> Icons.Filled.Schedule
        HistoryDayState.COMPLETED -> Icons.Filled.CheckCircle
        HistoryDayState.UNACHIEVED -> Icons.Filled.Error
    }
    val tint = when (state) {
        HistoryDayState.IN_PROGRESS -> MaterialTheme.colorScheme.secondary
        HistoryDayState.COMPLETED -> MaterialTheme.mataColors.statusSuccess
        HistoryDayState.UNACHIEVED -> MaterialTheme.colorScheme.error
    }
    Icon(icon, contentDescription = null, tint = tint, modifier = modifier)
}

@Composable
internal fun HistoryDialogItem.detailModalData(): TodoDetailModalData {
    val snapshot = when (this) {
        is HistoryDialogItem.Execution -> value.snapshot
        is HistoryDialogItem.Period -> value.snapshot
    }
    val scheduleFields = mutableListOf(
        TodoDetailField(
            label = stringResource(R.string.calendar_history_recurrence),
            value = if (snapshot.recurrenceRule.type.isCompletionBased) {
                pluralStringResource(
                    R.plurals.recurrence_completion_days,
                    snapshot.recurrenceRule.intervalDays ?: 1,
                    snapshot.recurrenceRule.intervalDays ?: 1,
                )
            } else recurrenceLabel(snapshot.recurrenceRule.type),
        ),
        TodoDetailField(
            label = stringResource(R.string.calendar_history_due),
            value = snapshot.dueMinutes?.let {
                stringResource(R.string.time_format, it / 60, it % 60)
            } ?: stringResource(R.string.label_not_set),
        ),
    )
    snapshot.dueDate?.let { dueDate ->
        scheduleFields += TodoDetailField(
            label = stringResource(R.string.todo_editor_due_date_label),
            value = dueDate.toShortDate(),
        )
    }
    scheduleFields += TodoDetailField(
        label = stringResource(R.string.todo_editor_carry_over_label),
        value = stringResource(
            if (snapshot.carryOverEnabled) R.string.label_enabled else R.string.label_disabled,
        ),
    )
    val historyFields = mutableListOf<TodoDetailField>()
    when (this) {
        is HistoryDialogItem.Execution -> {
            snapshot.scheduledLogicalDate?.let { scheduledDate ->
                scheduleFields += TodoDetailField(
                    label = stringResource(R.string.todo_editor_execution_date_label),
                    value = scheduledDate.toShortDate(),
                )
            }
            snapshot.resolvedLogicalDate
                ?.takeIf { it != snapshot.scheduledLogicalDate }
                ?.let { resolvedDate ->
                    historyFields += TodoDetailField(
                        label = stringResource(R.string.todo_resolution_date_label),
                        value = resolvedDate.toShortDate(),
                    )
                }
            historyFields += TodoDetailField(
                label = stringResource(R.string.calendar_history_logical_date),
                value = value.logicalDate.toShortDate(),
            )
            historyFields += TodoDetailField(
                label = stringResource(R.string.calendar_history_state),
                value = value.state.label(),
            )
            value.actedAt?.let {
                historyFields += TodoDetailField(
                    label = stringResource(R.string.calendar_history_operation_time),
                    value = formatEpochMillis(it),
                )
            }
        }
        is HistoryDialogItem.Period -> {
            historyFields += TodoDetailField(
                label = stringResource(R.string.calendar_history_period),
                value = stringResource(
                    R.string.calendar_history_period_range,
                    value.periodStart.toShortDate(),
                    value.periodEnd.toShortDate(),
                ),
            )
            historyFields += TodoDetailField(
                label = stringResource(R.string.calendar_history_result),
                value = stringResource(
                    R.string.calendar_history_result_count,
                    value.completedCount,
                    value.requiredCount,
                    stringResource(if (value.achieved) R.string.label_achieved else R.string.label_unachieved),
                ),
            )
        }
    }
    return TodoDetailModalData(
        title = snapshot.title,
        description = snapshot.description,
        category = TodoDetailCategory(
            name = snapshot.categoryName ?: stringResource(R.string.label_uncategorized),
            iconName = snapshot.categoryIconName,
            colorIndex = snapshot.categoryColorIndex,
        ),
        sections = listOf(
            TodoDetailSection(
                title = stringResource(R.string.todo_editor_section_schedule),
                fields = scheduleFields,
            ),
            TodoDetailSection(
                title = stringResource(R.string.todo_editor_section_notification),
                fields = listOf(
                    TodoDetailField(
                        label = stringResource(R.string.calendar_history_notifications),
                        value = todoNotificationSettingsText(snapshot.notifications),
                    ),
                ),
            ),
            TodoDetailSection(
                title = stringResource(R.string.archive_section_history),
                fields = historyFields,
            ),
        ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonthPickerDialog(
    displayedMonth: YearMonth,
    today: LocalDate,
    onSelect: (YearMonth) -> Unit,
    onDismiss: () -> Unit,
) {
    val todayMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val state = rememberDatePickerState(
        initialSelectedDateMillis = displayedMonth.atDay(1)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcTimeMillis <= todayMillis
            override fun isSelectableYear(year: Int): Boolean = year <= today.year
        },
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                state.selectedDateMillis?.let { millis ->
                    onSelect(YearMonth.from(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC)))
                }
            }) { Text(stringResource(R.string.action_confirm)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
    ) { DatePicker(state = state, title = { Text(stringResource(R.string.calendar_history_select_month)) }) }
}

@Composable
internal fun CalendarHistoryEffectHandler(
    effects: Flow<CalendarHistoryEffect>,
    snackbarHostState: SnackbarHostState,
    onRestoreAction: (HistoryActionUndoToken) -> Unit,
    undoWindowMillis: Long = CALENDAR_HISTORY_UNDO_WINDOW_MILLIS,
) {
    val resources = LocalResources.current
    val completionUndoneMessage = stringResource(R.string.calendar_history_completion_undone)
    val skipUndoneMessage = stringResource(R.string.calendar_history_skip_undone)
    val undoLabel = stringResource(R.string.action_undo)
    var pendingUndoJson by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingUndoExpiresAtMillis by rememberSaveable { mutableLongStateOf(0L) }
    val pendingUndo = remember(pendingUndoJson) {
        pendingUndoJson?.toHistoryActionUndoTokenOrNull()
    }

    LaunchedEffect(effects, resources, completionUndoneMessage, skipUndoneMessage, undoLabel) {
        effects.collect { effect ->
            when (effect) {
                is CalendarHistoryEffect.Message -> {
                    snackbarHostState.showSnackbar(resources.getString(effect.messageRes))
                }
                is CalendarHistoryEffect.ActionUndone -> {
                    pendingUndoJson = effect.token.toSavedStateJson()
                    pendingUndoExpiresAtMillis = SystemClock.elapsedRealtime() + undoWindowMillis
                }
            }
        }
    }

    LaunchedEffect(
        pendingUndoJson,
        pendingUndo,
        pendingUndoExpiresAtMillis,
        snackbarHostState,
        completionUndoneMessage,
        skipUndoneMessage,
        undoLabel,
        undoWindowMillis,
    ) {
        val token = pendingUndo ?: run {
            if (pendingUndoJson != null) pendingUndoJson = null
            return@LaunchedEffect
        }
        val remainingMillis = pendingUndoExpiresAtMillis - SystemClock.elapsedRealtime()
        if (remainingMillis <= 0L) {
            pendingUndoJson = null
            pendingUndoExpiresAtMillis = 0L
            return@LaunchedEffect
        }
        val result = withTimeoutOrNull(remainingMillis) {
            snackbarHostState.showSnackbar(
                message = if (token.state == TodoState.SKIPPED) {
                    skipUndoneMessage
                } else {
                    completionUndoneMessage
                },
                actionLabel = undoLabel,
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite,
            )
        }
        pendingUndoJson = null
        pendingUndoExpiresAtMillis = 0L
        if (result == SnackbarResult.ActionPerformed) {
            onRestoreAction(token)
        }
    }
}

private fun HistoryActionUndoToken.toSavedStateJson(): String = JSONObject()
    .put("id", id)
    .put("operationId", operationId)
    .put("todoId", todoId)
    .put("logicalDate", logicalDate.toString())
    .put("state", state.name)
    .put("actedAt", actedAt)
    .put("finalizedAt", finalizedAt)
    .put("definitionRevision", definitionRevision)
    .put("snapshotVersion", snapshotVersion)
    .put("snapshotJson", snapshotJson)
    .put("scheduledLogicalDate", scheduledLogicalDate.toString())
    .put("resolvedLogicalDate", resolvedLogicalDate?.toString() ?: JSONObject.NULL)
    .toString()

private fun String.toHistoryActionUndoTokenOrNull(): HistoryActionUndoToken? = runCatching {
    val json = JSONObject(this)
    HistoryActionUndoToken(
        id = json.getString("id"),
        operationId = json.getString("operationId"),
        todoId = json.getString("todoId"),
        logicalDate = LocalDate.parse(json.getString("logicalDate")),
        state = TodoState.valueOf(json.getString("state")),
        actedAt = json.getLong("actedAt"),
        finalizedAt = json.getLong("finalizedAt"),
        definitionRevision = json.getInt("definitionRevision"),
        snapshotVersion = json.getInt("snapshotVersion"),
        snapshotJson = json.getString("snapshotJson"),
        scheduledLogicalDate = LocalDate.parse(json.getString("scheduledLogicalDate")),
        resolvedLogicalDate = if (json.isNull("resolvedLogicalDate")) {
            null
        } else {
            LocalDate.parse(json.getString("resolvedLogicalDate"))
        },
    )
}.getOrNull()

internal const val CALENDAR_HISTORY_UNDO_WINDOW_MILLIS = 5_000L

@Composable
private fun ErrorArea(
    @androidx.annotation.StringRes messageRes: Int,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(messageRes))
        TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

@Composable
private fun historyEntrySupportingText(entry: HistoryEntry): String {
    val category = entry.snapshot.categoryName ?: stringResource(R.string.label_uncategorized)
    val due = entry.snapshot.dueMinutes?.let {
        stringResource(R.string.time_format, it / 60, it % 60)
    } ?: stringResource(R.string.label_not_set)
    return stringResource(R.string.calendar_history_entry_support, category, due, entry.state.label())
}

@Composable
private fun historyEntryScheduleText(entry: HistoryEntry): String? {
    val scheduledDate = entry.snapshot.scheduledLogicalDate ?: entry.logicalDate
    val executionDateText = scheduledDate
        .takeIf { it != entry.logicalDate }
        ?.let {
            stringResource(R.string.calendar_history_original_execution_date, it.toShortDate())
        }
    val dueDateText = entry.snapshot.dueDate
        ?.takeIf { it != scheduledDate }
        ?.let { stringResource(R.string.calendar_history_due_date, it.toShortDate()) }
    return listOfNotNull(executionDateText, dueDateText)
        .takeIf { it.isNotEmpty() }
        ?.joinToString("・")
}

@Composable
private fun HistoryDayState.label(): String = stringResource(
    when (this) {
        HistoryDayState.IN_PROGRESS -> R.string.label_in_progress
        HistoryDayState.COMPLETED -> R.string.label_completed
        HistoryDayState.UNACHIEVED -> R.string.label_unachieved
    },
)

@Composable
private fun TodoState.label(): String = stringResource(
    when (this) {
        TodoState.PENDING -> R.string.label_unfinished
        TodoState.COMPLETED -> R.string.label_completed
        TodoState.SKIPPED -> R.string.label_skipped
        TodoState.MISSED -> R.string.label_unfinished
    },
)

@Composable
private fun recurrenceLabel(type: RecurrenceType): String = stringResource(
    when (type) {
        RecurrenceType.ONCE -> R.string.label_no_recurrence
        RecurrenceType.DAILY -> R.string.label_daily
        RecurrenceType.WEEKDAYS -> R.string.label_weekdays
        RecurrenceType.SELECTED_WEEKDAYS -> R.string.label_selected_weekdays
        RecurrenceType.MONTHLY_DAY -> R.string.label_monthly_day
        RecurrenceType.MONTHLY_NTH_WEEKDAYS -> R.string.label_monthly_nth_weekdays
        RecurrenceType.MONTH_END -> R.string.label_month_end
        RecurrenceType.EVERY_N_DAYS -> R.string.label_every_n_days
        RecurrenceType.AFTER_COMPLETION_DAYS -> R.string.label_after_completion_days
        RecurrenceType.WEEKLY_COUNT -> R.string.label_weekly_count
        RecurrenceType.MONTHLY_COUNT -> R.string.label_monthly_count
    },
)

@Composable
private fun weekdayShortLabel(day: DayOfWeek): String = stringResource(
    when (day) {
        DayOfWeek.MONDAY -> R.string.weekday_monday
        DayOfWeek.TUESDAY -> R.string.weekday_tuesday
        DayOfWeek.WEDNESDAY -> R.string.weekday_wednesday
        DayOfWeek.THURSDAY -> R.string.weekday_thursday
        DayOfWeek.FRIDAY -> R.string.weekday_friday
        DayOfWeek.SATURDAY -> R.string.weekday_saturday
        DayOfWeek.SUNDAY -> R.string.weekday_sunday
    },
)

@Composable
private fun formatEpochMillis(value: Long): String = Instant.ofEpochMilli(value)
    .atZone(ZoneId.systemDefault())
    .format(DateTimeFormatter.ofPattern(stringResource(R.string.date_time_pattern), mataDisplayLocale()))

@Composable
private fun LocalDate.toShortDate(): String = format(
    DateTimeFormatter.ofPattern(stringResource(R.string.date_pattern_plain), mataDisplayLocale()),
)
