package com.mochisofts.mata.ui.archive

import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.mochisofts.mata.R
import com.mochisofts.mata.core.designsystem.navigation.MataAdaptiveNavigation
import com.mochisofts.mata.core.designsystem.navigation.MataAdaptiveLayoutInfo
import com.mochisofts.mata.core.designsystem.navigation.MataDestination
import com.mochisofts.mata.core.designsystem.navigation.MataNavigationType
import com.mochisofts.mata.core.designsystem.categoryIcon
import com.mochisofts.mata.core.designsystem.mataCategoryColor
import com.mochisofts.mata.core.designsystem.mataClickablePointer
import com.mochisofts.mata.core.designsystem.mataColors
import com.mochisofts.mata.core.designsystem.mataPageKeyScroll
import com.mochisofts.mata.core.designsystem.MataSnackbarHost
import com.mochisofts.mata.core.designsystem.MataCardLayout
import com.mochisofts.mata.core.designsystem.MataDetailBottomActions
import com.mochisofts.mata.core.designsystem.MataSectionCard
import com.mochisofts.mata.core.designsystem.mataCardSegmentShape
import com.mochisofts.mata.core.designsystem.mataCardColor
import com.mochisofts.mata.core.designsystem.mataPageColor
import com.mochisofts.mata.domain.model.ArchiveActionPreview
import com.mochisofts.mata.domain.model.ArchiveHistorySummary
import com.mochisofts.mata.domain.model.ArchiveSortOrder
import com.mochisofts.mata.domain.model.ArchivedHistoryItem
import com.mochisofts.mata.domain.model.ArchivedTodoItem
import com.mochisofts.mata.domain.model.HistoryEntry
import com.mochisofts.mata.domain.model.HistoryTodoSnapshot
import com.mochisofts.mata.domain.model.NotificationRelation
import com.mochisofts.mata.domain.model.NotificationUnit
import com.mochisofts.mata.domain.model.PeriodHistoryEntry
import com.mochisofts.mata.domain.model.RecurrenceRule
import com.mochisofts.mata.domain.model.RecurrenceType
import com.mochisofts.mata.domain.model.RecurrenceDayFilter
import com.mochisofts.mata.domain.model.TodoNotification
import com.mochisofts.mata.domain.model.TodoState
import com.mochisofts.mata.ui.common.TodoDetailCategory
import com.mochisofts.mata.ui.common.TodoDetailField
import com.mochisofts.mata.ui.common.TodoDetailFullScreen
import com.mochisofts.mata.ui.common.TodoDetailModalData
import com.mochisofts.mata.ui.common.TodoDetailSection
import com.mochisofts.mata.ui.common.TodoDefinitionCard
import com.mochisofts.mata.ui.common.ReadOnlyDetailTopAppBar
import com.mochisofts.mata.ui.common.todoNotificationSettingsText
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.mochisofts.mata.core.designsystem.mataDisplayLocale
import com.mochisofts.mata.core.designsystem.mataOrdinal
import androidx.compose.ui.res.pluralStringResource
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveListScreen(
    onDestination: (MataDestination) -> Unit,
    viewModel: ArchiveListViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val todos = viewModel.todos.collectAsLazyPagingItems()
    val history = viewModel.selectedHistory.collectAsLazyPagingItems()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val listState = rememberPagingRestorableLazyListState(
        loadedItemCount = todos.itemCount,
        initialPosition = viewModel.listScrollPosition,
        onPositionChanged = viewModel::updateListScrollPosition,
    )
    val detailListState = rememberPagingRestorableLazyListState(
        loadedItemCount = history.itemCount,
        leadingItemCount = 3,
        initialPosition = viewModel.detailScrollPosition,
        onPositionChanged = viewModel::updateDetailScrollPosition,
    )
    val resources = LocalResources.current
    var sortMenuExpanded by rememberSaveable { mutableStateOf(false) }
    var selectedHistoryId by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingListRestoreIndex by remember { mutableStateOf<Int?>(null) }
    val selectedHistory = selectedHistoryId?.let { id ->
        history.itemSnapshotList.items.firstOrNull { it.stableId == id }
    }
    val dismissHistory = {
        val dismissedId = selectedHistoryId
        selectedHistoryId = null
        val historyIndex = history.itemSnapshotList.items.indexOfFirst { it.stableId == dismissedId }
        if (historyIndex >= 0) {
            scope.launch { detailListState.scrollToItem(historyIndex + 3) }
        }
    }
    val closeDetail = {
        val closedTodoId = state.selectedTodoId
        val todoIndex = todos.itemSnapshotList.items.indexOfFirst { it.todo.id == closedTodoId }
        pendingListRestoreIndex = viewModel.listScrollPosition.index
            .takeIf { it > 0 }
            ?: todoIndex.takeIf { it >= 0 }
        viewModel.closeDetail()
    }

    BackHandler(state.selectedTodoId != null || state.searchActive) {
        if (state.selectedTodoId != null) closeDetail() else viewModel.closeSearch()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        todos.refresh()
        if (state.selectedTodoId != null) history.refresh()
    }
    LaunchedEffect(state.selectedTodoId, todos.itemCount, pendingListRestoreIndex) {
        val restoreIndex = pendingListRestoreIndex ?: return@LaunchedEffect
        if (state.selectedTodoId == null && restoreIndex < todos.itemCount) {
            listState.scrollToItem(restoreIndex)
            pendingListRestoreIndex = null
        }
    }
    LaunchedEffect(viewModel, resources) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ArchiveListEffect.Message -> {
                    snackbarHostState.showSnackbar(resources.getString(effect.messageRes))
                }
            }
        }
    }

    MataAdaptiveNavigation(
        selected = MataDestination.ARCHIVE,
        drawerState = drawerState,
        onSelect = onDestination,
    ) { layoutInfo ->
        if (!layoutInfo.useTwoPane && state.selectedTodoId != null) {
            ArchiveSelectedDetail(
                state = state,
                history = history,
                listState = detailListState,
                showTopBar = true,
                onBack = closeDetail,
                onAction = { action ->
                    state.selectedTodoId?.let { viewModel.requestAction(it, action) }
                },
                onHistoryClick = { selectedHistoryId = it.stableId },
                snackbarHostState = snackbarHostState,
                modifier = Modifier.fillMaxSize(),
            )
            return@MataAdaptiveNavigation
        }

        val pageColor = MaterialTheme.mataPageColor
        Scaffold(
            containerColor = pageColor,
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            if (state.searchActive) {
                                val focusManager = LocalFocusManager.current
                                TextField(
                                    value = state.searchQuery,
                                    onValueChange = viewModel::updateSearchQuery,
                                    placeholder = { Text(stringResource(R.string.archive_search_hint)) },
                                    singleLine = true,
                                    shape = MataCardLayout.InputShape,
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = MaterialTheme.mataCardColor,
                                        unfocusedContainerColor = MaterialTheme.mataCardColor,
                                    ),
                                )
                            } else {
                                Text(stringResource(R.string.archive_title))
                            }
                        },
                        navigationIcon = {
                            if (state.searchActive) {
                                IconButton(onClick = viewModel::closeSearch) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.content_description_close_search),
                                    )
                                }
                            } else if (layoutInfo.navigationType == MataNavigationType.MODAL_DRAWER) {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(
                                        Icons.Outlined.Menu,
                                        contentDescription = stringResource(R.string.content_description_open_menu),
                                    )
                                }
                            }
                        },
                        actions = {
                            if (!state.searchActive) {
                                IconButton(onClick = viewModel::openSearch) {
                                    Icon(
                                        Icons.Outlined.Search,
                                        contentDescription = stringResource(
                                            R.string.content_description_archive_search,
                                        ),
                                    )
                                }
                            }
                            Box {
                                IconButton(onClick = { sortMenuExpanded = true }) {
                                    Icon(
                                        Icons.AutoMirrored.Outlined.Sort,
                                        contentDescription = stringResource(
                                            R.string.content_description_archive_sort,
                                        ),
                                    )
                                }
                                DropdownMenu(
                                    expanded = sortMenuExpanded,
                                    onDismissRequest = { sortMenuExpanded = false },
                                ) {
                                    ArchiveSortOrder.entries.forEach { order ->
                                        DropdownMenuItem(
                                            text = { Text(archiveSortLabel(order)) },
                                            onClick = {
                                                sortMenuExpanded = false
                                                viewModel.setSortOrder(order)
                                            },
                                            leadingIcon = if (state.sortOrder == order) {
                                                { Icon(Icons.Outlined.CheckCircle, null) }
                                            } else {
                                                null
                                            },
                                        )
                                    }
                                }
                            }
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
        ) { padding ->
            if (layoutInfo.useTwoPane) {
                ArchiveTwoPaneContent(
                    layoutInfo = layoutInfo,
                    state = state,
                    todos = todos,
                    history = history,
                    listState = listState,
                    detailListState = detailListState,
                    onOpenDetail = viewModel::openDetail,
                    onAction = viewModel::requestAction,
                    onClearSearch = viewModel::closeSearch,
                    onCloseDetail = closeDetail,
                    onHistoryClick = { selectedHistoryId = it.stableId },
                    modifier = Modifier.fillMaxSize().padding(padding),
                )
            } else {
                ArchiveTodoList(
                    items = todos,
                    query = state.searchQuery.trim(),
                    selectedTodoId = null,
                    loadingPreviewTodoId = state.loadingPreviewTodoId,
                    runningTodoId = state.runningTodoId,
                    actionsEnabled = !state.dataChangesBlocked,
                    listState = listState,
                    onOpenDetail = viewModel::openDetail,
                    onAction = viewModel::requestAction,
                    onClearSearch = viewModel::closeSearch,
                    modifier = Modifier.fillMaxSize().padding(padding),
                )
            }
        }
    }

    state.preview?.let { preview ->
        ArchiveActionDialog(
            preview = preview,
            action = requireNotNull(state.previewAction),
            running = state.runningTodoId != null,
            enabled = !state.dataChangesBlocked,
            onConfirm = viewModel::confirmAction,
            onDismiss = viewModel::dismissAction,
        )
    }
    selectedHistory?.let { item ->
        ArchiveHistoryDialog(item = item, onDismiss = dismissHistory)
    }
}

@Composable
private fun rememberPagingRestorableLazyListState(
    loadedItemCount: Int,
    initialPosition: ArchiveScrollPosition,
    onPositionChanged: (index: Int, offset: Int) -> Unit,
    leadingItemCount: Int = 0,
): LazyListState {
    val listState = rememberLazyListState()
    var savedIndex by rememberSaveable { mutableIntStateOf(initialPosition.index) }
    var savedOffset by rememberSaveable { mutableIntStateOf(initialPosition.offset) }
    val targetPosition = remember {
        if (
            savedIndex > initialPosition.index ||
            (savedIndex == initialPosition.index && savedOffset > initialPosition.offset)
        ) {
            ArchiveScrollPosition(savedIndex, savedOffset)
        } else {
            initialPosition
        }
    }
    var restorationApplied by remember { mutableStateOf(false) }

    LaunchedEffect(loadedItemCount) {
        if (!restorationApplied && loadedItemCount > 0) {
            val availableItemCount = loadedItemCount + leadingItemCount
            if (targetPosition.index < availableItemCount) {
                listState.scrollToItem(targetPosition.index, targetPosition.offset)
                restorationApplied = true
            } else {
                // Paging without placeholders only exposes loaded rows. Visiting the current
                // tail requests the next page; repeat until the saved anchor is available.
                listState.scrollToItem(availableItemCount - 1)
            }
        }
    }
    LaunchedEffect(listState, restorationApplied) {
        if (!restorationApplied) return@LaunchedEffect
        var wasScrolling = false
        snapshotFlow {
            Triple(
                listState.firstVisibleItemIndex,
                listState.firstVisibleItemScrollOffset,
                listState.isScrollInProgress,
            )
        }.collect { (index, offset, scrolling) ->
            // A temporary empty Paging snapshot can clamp LazyListState to the header while
            // the composition is being recreated. Only persist an actual scroll gesture (and
            // its final settled frame), not that transient layout correction.
            if (scrolling || wasScrolling) {
                savedIndex = index
                savedOffset = offset
                onPositionChanged(index, offset)
            }
            wasScrolling = scrolling
        }
    }
    return listState
}

internal data class ArchivePaneWidths(
    val listWidthDp: Float,
    val detailWidthDp: Float,
)

internal fun archivePaneWidths(availableWidthDp: Float): ArchivePaneWidths {
    val gap = 24f
    val contentWidth = (availableWidthDp - gap).coerceAtLeast(0f)
    val listWidth = (contentWidth * 0.42f).coerceIn(320f, 400f)
    return ArchivePaneWidths(
        listWidthDp = listWidth,
        detailWidthDp = (contentWidth - listWidth).coerceAtLeast(392f),
    )
}

@Composable
private fun ArchiveTwoPaneContent(
    layoutInfo: MataAdaptiveLayoutInfo,
    state: ArchiveListUiState,
    todos: LazyPagingItems<ArchivedTodoItem>,
    history: LazyPagingItems<ArchivedHistoryItem>,
    listState: LazyListState,
    detailListState: LazyListState,
    onOpenDetail: (String) -> Unit,
    onAction: (String, ArchiveAction) -> Unit,
    onClearSearch: () -> Unit,
    onCloseDetail: () -> Unit,
    onHistoryClick: (ArchivedHistoryItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val widths = layoutInfo.twoPaneHinge?.let { hinge ->
        ArchivePaneWidths(
            listWidthDp = hinge.startPaneWidthDp,
            detailWidthDp = hinge.endPaneWidthDp,
        )
    } ?: archivePaneWidths(layoutInfo.availableContentWidthDp)
    val paneSpacing = (layoutInfo.twoPaneHinge?.gapDp ?: 24f).dp
    Row(
        modifier = modifier.padding(horizontal = layoutInfo.outerMarginDp.dp),
        horizontalArrangement = Arrangement.spacedBy(paneSpacing),
    ) {
        ArchiveTodoList(
            items = todos,
            query = state.searchQuery.trim(),
            selectedTodoId = state.selectedTodoId,
            loadingPreviewTodoId = state.loadingPreviewTodoId,
            runningTodoId = state.runningTodoId,
            actionsEnabled = !state.dataChangesBlocked,
            listState = listState,
            onOpenDetail = onOpenDetail,
            onAction = onAction,
            onClearSearch = onClearSearch,
            modifier = Modifier.width(widths.listWidthDp.dp).fillMaxSize(),
        )
        Surface(
            modifier = Modifier.width(widths.detailWidthDp.dp).fillMaxSize(),
            tonalElevation = 1.dp,
        ) {
            if (state.selectedTodoId == null) {
                Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.archive_two_pane_placeholder),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                ArchiveSelectedDetail(
                    state = state,
                    history = history,
                    listState = detailListState,
                    showTopBar = false,
                    onBack = onCloseDetail,
                    onAction = { action -> onAction(state.selectedTodoId, action) },
                    onHistoryClick = onHistoryClick,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArchiveSelectedDetail(
    state: ArchiveListUiState,
    history: LazyPagingItems<ArchivedHistoryItem>,
    listState: LazyListState,
    showTopBar: Boolean,
    onBack: () -> Unit,
    onAction: (ArchiveAction) -> Unit,
    onHistoryClick: (ArchivedHistoryItem) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState? = null,
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.mataPageColor,
        topBar = {
            if (showTopBar) {
                ReadOnlyDetailTopAppBar(
                    title = stringResource(R.string.archive_detail_title),
                    onClose = onBack,
                )
            }
        },
        bottomBar = {
            state.selectedItem?.let {
                ArchiveBottomActions(
                    enabled = !state.dataChangesBlocked &&
                        state.loadingPreviewTodoId == null && state.runningTodoId == null,
                    loading = state.loadingPreviewTodoId != null || state.runningTodoId != null,
                    onRestore = { onAction(ArchiveAction.RESTORE) },
                    onDelete = { onAction(ArchiveAction.DELETE) },
                )
            }
        },
        snackbarHost = {
            snackbarHostState?.let { MataSnackbarHost(it) }
        },
    ) { padding ->
        when {
            state.isDetailLoading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
            state.selectedItem != null -> ArchiveDetailContent(
                item = state.selectedItem,
                summary = state.selectedSummary,
                history = history,
                listState = listState,
                onHistoryClick = onHistoryClick,
                modifier = Modifier.fillMaxSize().padding(padding),
            )
            else -> Box(
                Modifier.fillMaxSize().padding(padding).padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(state.detailLoadErrorRes ?: R.string.error_todo_not_found),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun ArchiveTodoList(
    items: LazyPagingItems<ArchivedTodoItem>,
    query: String,
    selectedTodoId: String?,
    loadingPreviewTodoId: String?,
    runningTodoId: String?,
    actionsEnabled: Boolean,
    listState: LazyListState,
    onOpenDetail: (String) -> Unit,
    onAction: (String, ArchiveAction) -> Unit,
    onClearSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    when (val refresh = items.loadState.refresh) {
        LoadState.Loading -> Box(modifier, contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is LoadState.Error -> ArchiveErrorArea(
            messageRes = R.string.archive_list_load_error,
            onRetry = items::retry,
            modifier = modifier,
        )
        is LoadState.NotLoading -> {
            if (items.itemCount == 0) {
                ArchiveEmptyArea(query, onClearSearch, modifier)
            } else {
                LazyColumn(
                    modifier = modifier.mataPageKeyScroll(listState),
                    state = listState,
                    contentPadding = PaddingValues(
                        start = MataCardLayout.PageHorizontalPadding,
                        top = MataCardLayout.PageVerticalPadding,
                        end = MataCardLayout.PageHorizontalPadding,
                        bottom = MataCardLayout.PageVerticalPadding,
                    ),
                ) {
                    items(
                        count = items.itemCount,
                        key = { index -> items[index]?.todo?.id ?: "placeholder-$index" },
                    ) { index ->
                        val item = items[index] ?: return@items
                        val busy = item.todo.id == loadingPreviewTodoId || item.todo.id == runningTodoId
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = mataCardSegmentShape(index, items.itemCount),
                            color = MaterialTheme.mataCardColor,
                            tonalElevation = 1.dp,
                        ) {
                            Column {
                                ArchivedTodoRow(
                                    item = item,
                                    busy = busy,
                                    actionsEnabled = actionsEnabled,
                                    selected = item.todo.id == selectedTodoId,
                                    onClick = { onOpenDetail(item.todo.id) },
                                    onAction = { action -> onAction(item.todo.id, action) },
                                )
                                if (index < items.itemCount - 1) {
                                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                }
                            }
                        }
                    }
                    when (items.loadState.append) {
                        LoadState.Loading -> item {
                            Box(
                                Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center,
                            ) { CircularProgressIndicator(Modifier.size(28.dp)) }
                        }
                        is LoadState.Error -> item {
                            ArchiveInlineRetry(R.string.archive_more_load_error, items::retry)
                        }
                        is LoadState.NotLoading -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun ArchivedTodoRow(
    item: ArchivedTodoItem,
    busy: Boolean,
    actionsEnabled: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onAction: (ArchiveAction) -> Unit,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val categoryName = item.category?.name ?: stringResource(R.string.label_uncategorized)
    val recurrence = recurrenceDescription(item.todo.recurrenceRule)
    val period = activePeriodDescription(item)
    val archivedAt = formatEpochMillis(item.archivedAt)
    val semantics = listOf(item.todo.title, categoryName, recurrence, period, archivedAt).joinToString()
    ListItem(
        colors = ListItemDefaults.colors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                Color.Transparent
            },
        ),
        headlineContent = {
            Text(item.todo.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            Column {
                if (item.todo.description.isNotBlank()) {
                    Text(item.todo.description, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
                Text(stringResource(R.string.archive_category_recurrence, categoryName, recurrence))
                Text(period, style = MaterialTheme.typography.bodySmall)
                Text(
                    stringResource(R.string.archive_archived_at, archivedAt),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        },
        leadingContent = { ArchiveCategoryIcon(item) },
        trailingContent = {
            if (busy) {
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Box {
                    IconButton(onClick = { menuExpanded = true }, enabled = actionsEnabled) {
                        Icon(
                            Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.archive_row_actions),
                        )
                    }
                    ArchiveRowMenu(
                        expanded = menuExpanded,
                        enabled = actionsEnabled,
                        onDismiss = { menuExpanded = false },
                        onAction = {
                            menuExpanded = false
                            onAction(it)
                        },
                    )
                }
            }
        },
        modifier = Modifier
            .alpha(if (busy) 0.6f else 1f)
            .semantics {
                contentDescription = semantics
                this.selected = selected
            }
            .mataClickablePointer(enabled = !busy)
            .clickable(enabled = !busy, onClick = onClick),
    )
}

@Composable
private fun ArchiveRowMenu(
    expanded: Boolean,
    enabled: Boolean,
    onDismiss: () -> Unit,
    onAction: (ArchiveAction) -> Unit,
) {
    DropdownMenu(expanded = expanded, onDismissRequest = onDismiss) {
        DropdownMenuItem(
            enabled = enabled,
            text = { Text(stringResource(R.string.action_restore)) },
            leadingIcon = { Icon(Icons.Outlined.Restore, null) },
            onClick = { onAction(ArchiveAction.RESTORE) },
        )
        DropdownMenuItem(
            enabled = enabled,
            text = { Text(stringResource(R.string.action_delete_permanently)) },
            leadingIcon = {
                Icon(
                    Icons.Outlined.DeleteForever,
                    null,
                    tint = MaterialTheme.colorScheme.error,
                )
            },
            onClick = { onAction(ArchiveAction.DELETE) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveDetailScreen(
    onBack: () -> Unit,
    onFinished: (Int) -> Unit,
    onNotFound: () -> Unit,
    viewModel: ArchiveDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val history = viewModel.history.collectAsLazyPagingItems()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val detailListState = rememberLazyListState()
    val resources = LocalResources.current
    var selectedHistoryId by rememberSaveable { mutableStateOf<String?>(null) }
    val selectedHistory = selectedHistoryId?.let { id ->
        history.itemSnapshotList.items.firstOrNull { it.stableId == id }
    }
    val dismissHistory = {
        val dismissedId = selectedHistoryId
        selectedHistoryId = null
        val historyIndex = history.itemSnapshotList.items.indexOfFirst { it.stableId == dismissedId }
        if (historyIndex >= 0) {
            scope.launch { detailListState.scrollToItem(historyIndex + 3) }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { history.refresh() }
    LaunchedEffect(viewModel, resources) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is ArchiveDetailEffect.Message -> {
                    snackbarHostState.showSnackbar(resources.getString(effect.messageRes))
                }
                is ArchiveDetailEffect.Finished -> onFinished(effect.messageRes)
            }
        }
    }
    LaunchedEffect(state.isLoading, state.item, state.isRunningAction) {
        if (!state.isLoading && state.item == null && !state.isRunningAction) onNotFound()
    }

    Scaffold(
        containerColor = MaterialTheme.mataPageColor,
        topBar = {
            ReadOnlyDetailTopAppBar(
                title = stringResource(R.string.archive_detail_title),
                onClose = onBack,
            )
        },
        bottomBar = {
            state.item?.let {
                ArchiveBottomActions(
                    enabled = !state.dataChangesBlocked &&
                        !state.isLoadingPreview && !state.isRunningAction,
                    loading = state.isLoadingPreview || state.isRunningAction,
                    onRestore = { viewModel.requestAction(ArchiveAction.RESTORE) },
                    onDelete = { viewModel.requestAction(ArchiveAction.DELETE) },
                )
            }
        },
        snackbarHost = { MataSnackbarHost(snackbarHostState) },
    ) { padding ->
        when {
            state.isLoading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
            state.item != null -> ArchiveDetailContent(
                item = state.item,
                summary = state.summary,
                history = history,
                listState = detailListState,
                onHistoryClick = { selectedHistoryId = it.stableId },
                modifier = Modifier.fillMaxSize().padding(padding),
            )
        }
    }

    state.preview?.let { preview ->
        ArchiveActionDialog(
            preview = preview,
            action = requireNotNull(state.previewAction),
            running = state.isRunningAction,
            enabled = !state.dataChangesBlocked,
            onConfirm = viewModel::confirmAction,
            onDismiss = viewModel::dismissAction,
        )
    }
    selectedHistory?.let { item ->
        ArchiveHistoryDialog(item = item, onDismiss = dismissHistory)
    }
}

@Composable
private fun ArchiveDetailContent(
    item: ArchivedTodoItem?,
    summary: ArchiveHistorySummary?,
    history: LazyPagingItems<ArchivedHistoryItem>,
    listState: LazyListState = rememberLazyListState(),
    onHistoryClick: (ArchivedHistoryItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val archivedItem = item ?: return
    LazyColumn(
        modifier = modifier.mataPageKeyScroll(listState),
        state = listState,
        contentPadding = MataCardLayout.PageContentPadding,
    ) {
        item {
            TodoDefinitionCard(
                data = archivedItem.detailModalData(),
                sectionTitle = stringResource(R.string.archive_section_todo),
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            )
        }
        item {
            MataSectionCard(
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                title = stringResource(R.string.archive_section_summary),
            ) {
                ArchiveSummary(summary)
            }
        }
        item(key = "history-card-header") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                color = MaterialTheme.mataCardColor,
                tonalElevation = 1.dp,
            ) {
                ArchiveCardTitle(
                    labelRes = R.string.archive_section_history,
                    modifier = Modifier.padding(
                        horizontal = MataCardLayout.PageHorizontalPadding,
                        vertical = 16.dp,
                    ),
                )
            }
        }
        when (val refresh = history.loadState.refresh) {
            LoadState.Loading -> item(key = "history-card-loading") {
                ArchiveHistoryCardMiddle {
                    Box(
                        Modifier.fillMaxWidth().padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) { CircularProgressIndicator() }
                }
            }
            is LoadState.Error -> item(key = "history-card-error") {
                ArchiveHistoryCardMiddle {
                    ArchiveInlineRetry(R.string.archive_history_load_error, history::retry)
                }
            }
            is LoadState.NotLoading -> {
                if (history.itemCount == 0) {
                    item(key = "history-card-empty") {
                        ArchiveHistoryCardMiddle {
                            Text(
                                stringResource(R.string.archive_history_empty),
                                modifier = Modifier.padding(
                                    horizontal = MataCardLayout.PageHorizontalPadding,
                                    vertical = 16.dp,
                                ),
                            )
                        }
                    }
                } else {
                    items(
                        count = history.itemCount,
                        key = { index -> history[index]?.stableId ?: "history-placeholder-$index" },
                    ) { index ->
                        ArchiveHistoryCardMiddle {
                            val historyItem = history[index]
                            if (historyItem != null) {
                                ArchiveHistoryRow(historyItem) { onHistoryClick(historyItem) }
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
        }
        item(key = "history-card-footer") {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                color = MaterialTheme.mataCardColor,
                tonalElevation = 1.dp,
            ) {
                when (history.loadState.append) {
                    LoadState.Loading -> Box(
                        Modifier.fillMaxWidth().padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) { CircularProgressIndicator(Modifier.size(28.dp)) }
                    is LoadState.Error -> {
                        ArchiveInlineRetry(R.string.archive_more_load_error, history::retry)
                    }
                    is LoadState.NotLoading -> Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun ArchiveHistoryCardMiddle(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.mataCardColor,
        tonalElevation = 1.dp,
    ) {
        content()
    }
}

@Composable
private fun ArchivedTodoItem.detailModalData(): TodoDetailModalData {
    val item = this
    val todo = item.todo
    val scheduleFields = buildList {
        add(TodoDetailField(stringResource(R.string.archive_label_schedule), activePeriodDescription(item)))
        add(TodoDetailField(stringResource(R.string.archive_label_recurrence), recurrenceDescription(todo.recurrenceRule)))
        add(
            TodoDetailField(
                stringResource(R.string.archive_label_holiday),
                stringResource(
                    if (todo.recurrenceType == RecurrenceType.WEEKDAYS) {
                        R.string.archive_holiday_excluded
                    } else if (todo.recurrenceRule.dayFilter == RecurrenceDayFilter.WEEKDAYS) {
                        R.string.archive_holiday_excluded
                    } else if (
                        todo.recurrenceRule.dayFilter == RecurrenceDayFilter.WEEKENDS_HOLIDAYS
                    ) {
                        R.string.archive_holiday_included
                    } else {
                        R.string.archive_holiday_not_excluded
                    },
                ),
            ),
        )
        add(
            TodoDetailField(
                stringResource(R.string.archive_label_due),
                todo.dueMinutes?.let { minutes ->
                    stringResource(R.string.time_format, minutes / 60, minutes % 60)
                } ?: stringResource(R.string.archive_due_none),
            ),
        )
        if (todo.recurrenceType == RecurrenceType.ONCE) {
            add(
                TodoDetailField(
                    stringResource(R.string.todo_editor_due_date_label),
                    todo.dueDate?.toPlainDate()
                        ?: stringResource(R.string.todo_editor_due_date_same_as_execution),
                ),
            )
        }
        add(
            TodoDetailField(
                stringResource(R.string.todo_editor_carry_over_label),
                stringResource(if (todo.carryOverEnabled) R.string.label_enabled else R.string.label_disabled),
            ),
        )
    }
    return TodoDetailModalData(
        title = todo.title,
        description = todo.description,
        category = TodoDetailCategory(
            name = item.category?.name ?: stringResource(R.string.label_uncategorized),
            iconName = item.category?.iconName,
            colorIndex = item.category?.colorIndex,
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
                        stringResource(R.string.archive_label_notifications),
                        notificationDescription(todo.notifications),
                    ),
                ),
            ),
            TodoDetailSection(
                title = stringResource(R.string.archive_section_archive_info),
                fields = listOf(
                    TodoDetailField(
                        stringResource(R.string.archive_label_archived_at),
                        formatEpochMillis(item.archivedAt),
                    ),
                ),
            ),
        ),
    )
}

@Composable
private fun ArchiveSummary(summary: ArchiveHistorySummary?) {
    if (summary == null) {
        Box(
            Modifier.fillMaxWidth().padding(16.dp),
            contentAlignment = Alignment.Center,
        ) { CircularProgressIndicator(Modifier.size(28.dp)) }
        return
    }
    Column(Modifier.fillMaxWidth()) {
        Text(stringResource(R.string.archive_summary_completed, summary.completedCount))
        Text(stringResource(R.string.archive_summary_missed, summary.missedCount))
        Text(stringResource(R.string.archive_summary_skipped, summary.skippedCount))
        Text(stringResource(R.string.archive_summary_period, summary.periodResultCount))
        Text(
            stringResource(R.string.archive_summary_total, summary.totalCount),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun ArchiveHistoryRow(item: ArchivedHistoryItem, onClick: () -> Unit) {
    when (item) {
        is ArchivedHistoryItem.Execution -> {
            val entry = item.entry
            ListItem(
                headlineContent = { Text(entry.snapshot.title, maxLines = 2) },
                supportingContent = {
                    Text(
                        stringResource(
                            R.string.archive_execution_support,
                            entry.logicalDate.toPlainDate(),
                            todoStateLabel(entry.state),
                            entry.snapshot.dueMinutes?.let { minutes ->
                                stringResource(R.string.time_format, minutes / 60, minutes % 60)
                            } ?: stringResource(R.string.archive_due_none),
                        ),
                    )
                    entry.actedAt?.let { Text(formatEpochMillis(it)) }
                },
                leadingContent = { ExecutionStateIcon(entry.state) },
                trailingContent = { SnapshotCategoryIcon(entry.snapshot) },
                modifier = Modifier.mataClickablePointer().clickable(onClick = onClick),
            )
        }
        is ArchivedHistoryItem.Period -> {
            val entry = item.entry
            ListItem(
                headlineContent = { Text(entry.snapshot.title, maxLines = 2) },
                supportingContent = {
                    Text(
                        stringResource(
                            R.string.archive_period_support,
                            entry.periodStart.toPlainDate(),
                            entry.periodEnd.toPlainDate(),
                            entry.completedCount,
                            entry.requiredCount,
                            stringResource(
                                if (entry.achieved) R.string.label_achieved else R.string.label_unachieved,
                            ),
                        ),
                    )
                },
                leadingContent = { Icon(Icons.Outlined.History, null) },
                trailingContent = { SnapshotCategoryIcon(entry.snapshot) },
                modifier = Modifier.mataClickablePointer().clickable(onClick = onClick),
            )
        }
    }
}

@Composable
private fun ArchiveBottomActions(
    enabled: Boolean,
    loading: Boolean,
    onRestore: () -> Unit,
    onDelete: () -> Unit,
) {
    MataDetailBottomActions(
        primaryLabel = stringResource(R.string.action_restore),
        primaryIcon = Icons.Outlined.Restore,
        onPrimary = onRestore,
        onDelete = onDelete,
        enabled = enabled,
        loading = loading,
    )
}

@Composable
private fun ArchiveActionDialog(
    preview: ArchiveActionPreview,
    action: ArchiveAction,
    running: Boolean,
    enabled: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = { if (!running) onDismiss() },
        icon = {
            Icon(
                if (action == ArchiveAction.RESTORE) Icons.Outlined.Restore else Icons.Outlined.DeleteForever,
                contentDescription = null,
            )
        },
        title = {
            Text(
                stringResource(
                    if (action == ArchiveAction.RESTORE) {
                        R.string.archive_restore_dialog_title
                    } else {
                        R.string.archive_delete_dialog_title
                    },
                ),
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (action == ArchiveAction.RESTORE) {
                    Text(stringResource(R.string.archive_restore_dialog_message, preview.title))
                    if (!preview.hasFutureOccurrence) {
                        Text(
                            stringResource(R.string.archive_restore_no_future),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                    if (preview.notificationSettingCount > 0) {
                        Text(
                            stringResource(
                                R.string.archive_restore_notifications,
                                preview.notificationSettingCount,
                            ),
                        )
                    }
                    if (preview.unavailableNotificationCount > 0) {
                        Text(
                            stringResource(
                                R.string.archive_restore_notifications_unavailable,
                                preview.unavailableNotificationCount,
                            ),
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                } else {
                    Text(
                        stringResource(
                            R.string.archive_delete_dialog_message,
                            preview.title,
                            preview.historySummary.executionCount,
                            preview.historySummary.periodResultCount,
                        ),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = !running && enabled,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = if (action == ArchiveAction.DELETE) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                ),
            ) {
                if (running) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    stringResource(
                        if (action == ArchiveAction.RESTORE) {
                            R.string.action_restore
                        } else {
                            R.string.action_delete_permanently
                        },
                    ),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !running) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun ArchiveHistoryDialog(item: ArchivedHistoryItem, onDismiss: () -> Unit) {
    TodoDetailFullScreen(data = item.detailModalData(), onDismiss = onDismiss)
}

@Composable
private fun ArchivedHistoryItem.detailModalData(): TodoDetailModalData {
    val snapshot = when (this) {
        is ArchivedHistoryItem.Execution -> entry.snapshot
        is ArchivedHistoryItem.Period -> entry.snapshot
    }
    val scheduleFields = mutableListOf(
        TodoDetailField(
            label = stringResource(R.string.archive_label_recurrence),
            value = recurrenceDescription(snapshot.recurrenceRule),
        ),
        TodoDetailField(
            label = stringResource(R.string.archive_label_due),
            value = snapshot.dueMinutes?.let {
                stringResource(R.string.time_format, it / 60, it % 60)
            } ?: stringResource(R.string.label_not_set),
        ),
    )
    snapshot.dueDate?.let { dueDate ->
        scheduleFields += TodoDetailField(
            label = stringResource(R.string.todo_editor_due_date_label),
            value = dueDate.toPlainDate(),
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
        is ArchivedHistoryItem.Execution -> {
            snapshot.scheduledLogicalDate?.let { scheduledDate ->
                scheduleFields += TodoDetailField(
                    label = stringResource(R.string.todo_editor_execution_date_label),
                    value = scheduledDate.toPlainDate(),
                )
            }
            snapshot.resolvedLogicalDate
                ?.takeIf { it != snapshot.scheduledLogicalDate }
                ?.let { resolvedDate ->
                    historyFields += TodoDetailField(
                        label = stringResource(R.string.todo_resolution_date_label),
                        value = resolvedDate.toPlainDate(),
                    )
                }
            historyFields += TodoDetailField(
                label = stringResource(R.string.calendar_history_logical_date),
                value = entry.logicalDate.toPlainDate(),
            )
            historyFields += TodoDetailField(
                label = stringResource(R.string.calendar_history_state),
                value = todoStateLabel(entry.state),
            )
            entry.actedAt?.let {
                historyFields += TodoDetailField(
                    label = stringResource(R.string.calendar_history_operation_time),
                    value = formatEpochMillis(it),
                )
            }
        }
        is ArchivedHistoryItem.Period -> {
            historyFields += TodoDetailField(
                label = stringResource(R.string.calendar_history_period),
                value = stringResource(
                    R.string.calendar_history_period_range,
                    entry.periodStart.toPlainDate(),
                    entry.periodEnd.toPlainDate(),
                ),
            )
            historyFields += TodoDetailField(
                label = stringResource(R.string.calendar_history_result),
                value = stringResource(
                    R.string.calendar_history_result_count,
                    entry.completedCount,
                    entry.requiredCount,
                    stringResource(if (entry.achieved) R.string.label_achieved else R.string.label_unachieved),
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
                        label = stringResource(R.string.archive_label_notifications),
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

@Composable
private fun ArchiveCategoryIcon(item: ArchivedTodoItem) {
    val color = mataCategoryColor(item.category?.colorIndex)
    Box(
        Modifier.size(40.dp).background(color.copy(alpha = 0.16f), MaterialTheme.shapes.large),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            categoryIcon(item.category?.iconName ?: DEFAULT_CATEGORY_ICON),
            contentDescription = item.category?.name ?: stringResource(R.string.label_uncategorized),
            tint = color,
        )
    }
}

@Composable
private fun SnapshotCategoryIcon(snapshot: HistoryTodoSnapshot) {
    val color = mataCategoryColor(snapshot.categoryColorIndex)
    Icon(
        categoryIcon(snapshot.categoryIconName ?: DEFAULT_CATEGORY_ICON),
        contentDescription = snapshot.categoryName ?: stringResource(R.string.label_uncategorized),
        tint = color,
    )
}

@Composable
private fun ExecutionStateIcon(state: TodoState) {
    val icon = when (state) {
        TodoState.COMPLETED -> Icons.Outlined.CheckCircle
        TodoState.SKIPPED -> Icons.Outlined.SkipNext
        TodoState.MISSED, TodoState.PENDING -> Icons.Outlined.ErrorOutline
    }
    val tint = when (state) {
        TodoState.COMPLETED -> MaterialTheme.mataColors.statusSuccess
        TodoState.SKIPPED -> MaterialTheme.colorScheme.onSurfaceVariant
        TodoState.MISSED, TodoState.PENDING -> MaterialTheme.colorScheme.error
    }
    Icon(icon, contentDescription = todoStateLabel(state), tint = tint)
}

@Composable
private fun ArchiveCardTitle(
    @StringRes labelRes: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        stringResource(labelRes),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.fillMaxWidth(),
    )
}

@Composable
private fun ArchiveEmptyArea(query: String, onClearSearch: () -> Unit, modifier: Modifier) {
    Column(
        modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(Icons.Outlined.Archive, null, Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(if (query.isBlank()) R.string.archive_empty else R.string.archive_search_empty),
        )
        if (query.isNotBlank()) {
            TextButton(onClick = onClearSearch) {
                Text(stringResource(R.string.archive_clear_search))
            }
        }
    }
}

@Composable
private fun ArchiveErrorArea(
    @StringRes messageRes: Int,
    onRetry: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier.padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(stringResource(messageRes))
        TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

@Composable
private fun ArchiveInlineRetry(@StringRes messageRes: Int, onRetry: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(messageRes))
        TextButton(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

@Composable
private fun activePeriodDescription(item: ArchivedTodoItem): String {
    val todo = item.todo
    val start = todo.startDate.toPlainDate()
    return when {
        todo.recurrenceType == RecurrenceType.ONCE ->
            stringResource(R.string.archive_period_single, start)
        todo.endDate == null ->
            stringResource(R.string.archive_period_indefinite, start)
        else ->
            stringResource(R.string.archive_period_range, start, todo.endDate.toPlainDate())
    }
}

@Composable
private fun recurrenceDescription(rule: RecurrenceRule): String = when (rule.type) {
    RecurrenceType.ONCE -> stringResource(R.string.label_no_recurrence)
    RecurrenceType.DAILY -> stringResource(R.string.label_daily)
    RecurrenceType.WEEKDAYS -> stringResource(R.string.label_weekdays)
    RecurrenceType.SELECTED_WEEKDAYS -> when (rule.dayFilter) {
        RecurrenceDayFilter.WEEKDAYS -> stringResource(R.string.label_weekdays)
        RecurrenceDayFilter.WEEKENDS_HOLIDAYS ->
            stringResource(R.string.todo_editor_day_filter_weekends_holidays)
        else -> {
            val labels = mutableListOf<String>()
            DayOfWeek.entries.filter { it in rule.selectedWeekdays }.forEach { day ->
                labels += weekdayLabel(day)
            }
            stringResource(
                R.string.archive_selected_weekdays_format,
                labels.joinToString(stringResource(R.string.list_separator_middle_dot)),
            )
        }
    }
    RecurrenceType.MONTHLY_DAY -> stringResource(
        R.string.todo_recurrence_monthly_day_format,
        rule.monthlyDay ?: 1,
    )
    RecurrenceType.MONTHLY_NTH_WEEKDAYS -> {
        val labels = rule.monthlyNthWeekdays
            .sortedWith(compareBy({ it.ordinal }, { it.dayOfWeek.value }))
            .map { value ->
                stringResource(
                    R.string.todo_recurrence_nth_weekday_item_format,
                    mataOrdinal(value.ordinal),
                    weekdayLabel(value.dayOfWeek),
                )
            }
        stringResource(
            R.string.todo_recurrence_monthly_nth_weekdays_format,
            labels.joinToString(stringResource(R.string.list_separator_middle_dot)),
        )
    }
    RecurrenceType.MONTH_END -> stringResource(R.string.label_month_end)
    RecurrenceType.EVERY_N_DAYS -> pluralStringResource(
        R.plurals.recurrence_interval_days,
        rule.intervalDays ?: 1,
        rule.intervalDays ?: 1,
    )
    RecurrenceType.AFTER_COMPLETION_DAYS -> pluralStringResource(
        R.plurals.recurrence_completion_days,
        rule.intervalDays ?: 1,
        rule.intervalDays ?: 1,
    )
    RecurrenceType.WEEKLY_COUNT -> {
        val period = stringResource(
            R.string.todo_recurrence_weekly_interval_count_format,
            rule.periodWeeks,
            rule.requiredCount ?: 1,
        )
        val filter = when (rule.dayFilter) {
            RecurrenceDayFilter.ALL -> null
            RecurrenceDayFilter.WEEKDAYS -> stringResource(R.string.label_weekdays)
            RecurrenceDayFilter.WEEKENDS_HOLIDAYS ->
                stringResource(R.string.todo_editor_day_filter_weekends_holidays)
            RecurrenceDayFilter.CUSTOM -> {
                val labels = mutableListOf<String>()
                DayOfWeek.entries.filter { it in rule.selectedWeekdays }.forEach { day ->
                    labels += weekdayLabel(day)
                }
                stringResource(
                    R.string.archive_selected_weekdays_format,
                    labels.joinToString(stringResource(R.string.list_separator_middle_dot)),
                )
            }
        }
        filter?.let {
            stringResource(R.string.todo_recurrence_with_day_filter_format, period, it)
        } ?: period
    }
    RecurrenceType.MONTHLY_COUNT -> stringResource(
        R.string.todo_recurrence_monthly_count_format,
        rule.requiredCount ?: 1,
    )
}

@Composable
private fun notificationDescription(notifications: List<TodoNotification>): String {
    if (notifications.isEmpty()) return stringResource(R.string.archive_notifications_none)
    val labels = mutableListOf<String>()
    notifications.forEach { notification ->
        labels += when (notification.relation) {
            NotificationRelation.AT -> stringResource(R.string.notification_relation_at)
            NotificationRelation.BEFORE -> stringResource(
                R.string.notification_relation_before_format,
                notification.amount,
                notificationUnitLabel(notification.unit),
            )
            NotificationRelation.AFTER -> stringResource(
                R.string.notification_relation_after_format,
                notification.amount,
                notificationUnitLabel(notification.unit),
            )
        }
    }
    return labels.joinToString()
}

@Composable
private fun notificationUnitLabel(unit: NotificationUnit): String = stringResource(
    when (unit) {
        NotificationUnit.MINUTE -> R.string.unit_minute
        NotificationUnit.HOUR -> R.string.unit_hour
        NotificationUnit.DAY -> R.string.unit_day
    },
)

@Composable
private fun weekdayLabel(day: DayOfWeek): String = stringResource(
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
private fun todoStateLabel(state: TodoState): String = stringResource(
    when (state) {
        TodoState.PENDING -> R.string.label_pending
        TodoState.COMPLETED -> R.string.label_completed
        TodoState.SKIPPED -> R.string.label_skipped
        TodoState.MISSED -> R.string.label_missed
    },
)

@Composable
private fun archiveSortLabel(order: ArchiveSortOrder): String = stringResource(
    when (order) {
        ArchiveSortOrder.NEWEST -> R.string.archive_sort_newest
        ArchiveSortOrder.OLDEST -> R.string.archive_sort_oldest
        ArchiveSortOrder.TITLE -> R.string.archive_sort_title
    },
)

@Composable
private fun LocalDate.toPlainDate(): String = format(
    DateTimeFormatter.ofPattern(stringResource(R.string.date_pattern_plain), mataDisplayLocale()),
)

@Composable
private fun formatEpochMillis(value: Long): String = Instant.ofEpochMilli(value)
    .atZone(ZoneId.systemDefault())
    .format(DateTimeFormatter.ofPattern(stringResource(R.string.date_time_pattern), mataDisplayLocale()))

private const val DEFAULT_CATEGORY_ICON = "CategoryOff"
