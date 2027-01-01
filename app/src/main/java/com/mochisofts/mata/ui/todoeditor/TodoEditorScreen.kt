package com.mochisofts.mata.ui.todoeditor

import android.Manifest
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Archive
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.Lifecycle
import com.mochisofts.mata.R
import com.mochisofts.mata.core.designsystem.mataClickablePointer
import com.mochisofts.mata.core.designsystem.mataPageKeyScroll
import com.mochisofts.mata.core.designsystem.mataCategoryColor
import com.mochisofts.mata.core.designsystem.MataCardLayout
import com.mochisofts.mata.core.designsystem.MataSectionCard
import com.mochisofts.mata.core.designsystem.mataPageColor
import com.mochisofts.mata.domain.model.RecurrenceDayFilter
import com.mochisofts.mata.domain.model.RecurrenceProgress
import com.mochisofts.mata.domain.model.RecurrenceType
import com.mochisofts.mata.domain.model.HolidayYearStatus
import com.mochisofts.mata.domain.model.Todo
import com.mochisofts.mata.domain.model.nextOccurrences
import com.mochisofts.mata.domain.model.nextCompletionScheduledDate
import com.mochisofts.mata.domain.model.recurrencePeriod
import com.mochisofts.mata.domain.model.usesHolidayData
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import com.mochisofts.mata.core.designsystem.mataDisplayLocale
import com.mochisofts.mata.core.designsystem.mataOrdinal

private enum class DatePickerTarget {
    START,
    END,
    DUE,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoEditorScreen(
    onBack: () -> Unit,
    onAddCategory: () -> Unit = {},
    onSaved: (Boolean) -> Unit,
    onNotFound: () -> Unit,
    viewModel: TodoEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showDiscardDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showArchiveDialog by remember { mutableStateOf(false) }
    var dateField by remember { mutableStateOf<DatePickerTarget?>(null) }
    var showRecurrenceSheet by remember { mutableStateOf(false) }
    var showNotificationPermissionRationale by remember { mutableStateOf(false) }
    var showPastNotificationWarning by remember { mutableStateOf(false) }
    var initialFocusRequested by rememberSaveable { mutableStateOf(false) }
    val titleFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val snackbarHostState = remember { SnackbarHostState() }
    val selectedCategoryRemovedMessage = stringResource(R.string.todo_editor_selected_category_removed)
    val context = LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) {
        viewModel.notificationPermissionRequestFinished()
    }
    val systemSettingsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshNotificationStatus()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refreshNotificationStatus()
    }

    LaunchedEffect(state.isLoading, state.isNew) {
        if (!state.isLoading && state.isNew && !initialFocusRequested) {
            titleFocusRequester.requestFocus()
            keyboardController?.show()
            initialFocusRequested = true
        }
    }

    fun requestBack() {
        if (state.isDirty) showDiscardDialog = true else onBack()
    }
    BackHandler(onBack = ::requestBack)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is TodoEditorEffect.Saved -> onSaved(effect.isNew)
                TodoEditorEffect.Deleted -> onSaved(false)
                TodoEditorEffect.Archived -> onSaved(false)
                TodoEditorEffect.ExplainNotificationPermission -> {
                    showNotificationPermissionRationale = true
                }
                TodoEditorEffect.SelectedCategoryRemoved -> {
                    snackbarHostState.showSnackbar(selectedCategoryRemovedMessage)
                }
                TodoEditorEffect.NotFound -> onNotFound()
            }
        }
    }

    val pageColor = MaterialTheme.mataPageColor
    Scaffold(
        containerColor = pageColor,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            stringResource(
                                if (state.isNew) R.string.todo_editor_add_title
                                else R.string.todo_editor_edit_title,
                            ),
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = ::requestBack) {
                            Icon(
                                Icons.AutoMirrored.Outlined.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    },
                    actions = {
                        if (!state.isNew) {
                            IconButton(onClick = { showArchiveDialog = true }, enabled = !state.isSaving) {
                                Icon(
                                    Icons.Outlined.Archive,
                                    contentDescription = stringResource(
                                        R.string.content_description_archive_todo,
                                    ),
                                )
                            }
                            IconButton(onClick = { showDeleteDialog = true }, enabled = !state.isSaving) {
                                Icon(
                                    Icons.Outlined.Delete,
                                    contentDescription = stringResource(R.string.content_description_delete_todo),
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                if (state.hasPastNotificationForCurrentOccurrence) {
                                    showPastNotificationWarning = true
                                } else {
                                    viewModel.save()
                                }
                            },
                            enabled = state.canSave && (state.isDirty || state.isReRegistration),
                        ) {
                            Text(stringResource(R.string.action_save))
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
    ) { padding ->
        if (state.isLoading) {
            Column(
                Modifier.fillMaxSize().padding(padding),
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator(Modifier.padding(32.dp))
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .imePadding()
                    .padding(MataCardLayout.PageContentPadding),
                verticalArrangement = Arrangement.spacedBy(MataCardLayout.CardSpacing),
            ) {
                if (state.isReRegistration) {
                    MataSectionCard(title = stringResource(R.string.incomplete_register), modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.incomplete_register_explanation))
                    }
                }
                MataSectionCard(
                    title = stringResource(R.string.todo_editor_section_basic_information),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                OutlinedTextField(
                    value = state.title,
                    onValueChange = viewModel::setTitle,
                    shape = MataCardLayout.InputShape,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(titleFocusRequester)
                        .testTag(TODO_EDITOR_TITLE_TAG),
                    label = { Text(stringResource(R.string.todo_editor_title_label)) },
                    singleLine = true,
                    supportingText = {
                        Text(stringResource(R.string.character_counter_format, state.title.length, 100))
                    },
                    isError = state.title.trim().isEmpty() || state.title.length > 100,
                    colors = state.categoryInputColors(),
                )
                OutlinedTextField(
                    value = state.description,
                    onValueChange = viewModel::setDescription,
                    shape = MataCardLayout.InputShape,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.todo_editor_description_label)) },
                    minLines = 3,
                    supportingText = {
                        Text(stringResource(R.string.character_counter_format, state.description.length, 1000))
                    },
                    isError = state.description.length > 1000,
                    colors = state.categoryInputColors(),
                )
                CategorySelector(
                    state = state,
                    onSelect = viewModel::setCategory,
                    onAddCategory = onAddCategory,
                )
                }

                MataSectionCard(
                    title = stringResource(R.string.todo_editor_section_schedule),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                DateField(
                    state = state,
                    value = state.startDate,
                    labelRes = if (state.recurrenceType == RecurrenceType.ONCE) {
                        R.string.todo_editor_execution_date_label
                    } else {
                        R.string.todo_editor_start_date_label
                    },
                    onClick = { dateField = DatePickerTarget.START },
                )
                RecurrenceSelector(state) { showRecurrenceSheet = true }
                RecurrenceParameters(state, viewModel)

                if (state.recurrenceType != RecurrenceType.ONCE) {
                    val selectedEndDate = state.endDate
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.todo_editor_specify_end_date))
                            Text(
                                if (selectedEndDate == null) {
                                    stringResource(R.string.todo_editor_indefinite)
                                } else {
                                    selectedEndDate.toDisplayDate()
                                },
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = selectedEndDate != null,
                            onCheckedChange = { enabled ->
                                viewModel.setEndDate(state.startDate.takeIf { enabled })
                            },
                        )
                    }
                    selectedEndDate?.let { endDate ->
                        DateField(
                            state = state,
                            value = endDate,
                            labelRes = R.string.todo_editor_end_date_label,
                            isError = endDate.isBefore(state.startDate),
                            onClick = { dateField = DatePickerTarget.END },
                        )
                        if (endDate.isBefore(state.startDate)) {
                            Text(
                                stringResource(R.string.error_todo_end_date_before_start),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }

                if (state.recurrenceType == RecurrenceType.ONCE) {
                    val dueDate = state.dueDate
                    DateField(
                        state = state,
                        value = dueDate ?: state.startDate,
                        displayValueOverride = if (dueDate == null) {
                            stringResource(R.string.todo_editor_due_date_same_as_execution)
                        } else {
                            null
                        },
                        labelRes = R.string.todo_editor_due_date_label,
                        isError = dueDate?.isBefore(state.startDate) == true,
                        onClick = { dateField = DatePickerTarget.DUE },
                    )
                    if (dueDate != null) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(onClick = { viewModel.setDueDate(null) }) {
                                Text(stringResource(R.string.action_clear))
                            }
                        }
                        if (dueDate.isBefore(state.startDate)) {
                            Text(
                                stringResource(R.string.error_todo_due_date_before_start),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }

                DueTimeSelector(state.dueMinutes, viewModel::setDueMinutes)
                if (!state.recurrenceType.isCountBased) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.todo_editor_carry_over_label))
                            Text(
                                stringResource(
                                    if (state.recurrenceType.isCompletionBased) R.string.todo_editor_completion_carry_over
                                    else R.string.todo_editor_carry_over_description,
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        Switch(
                            checked = state.effectiveCarryOverEnabled,
                            onCheckedChange = viewModel::setCarryOverEnabled,
                            enabled = !state.recurrenceType.isCompletionBased,
                            modifier = Modifier.testTag(TODO_EDITOR_CARRY_OVER_TAG),
                        )
                    }
                }
                SchedulePreview(state)
                }

                MataSectionCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        NotificationEditorSection(
                            state = state,
                            viewModel = viewModel,
                            onOpenNotificationSettings = {
                                systemSettingsLauncher.launch(
                                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                                )
                            },
                            onOpenExactAlarmSettings = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                    systemSettingsLauncher.launch(
                                        Intent(
                                            Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                            Uri.parse("package:${context.packageName}"),
                                        ),
                                    )
                                }
                            },
                        )
                    }
                }

                state.errorMessageRes?.let {
                    Text(stringResource(it), color = MaterialTheme.colorScheme.error)
                }
                if (state.isSaving) CircularProgressIndicator()
            }
        }
    }

    dateField?.let { target ->
        val selectedDate = when (target) {
            DatePickerTarget.START -> state.startDate
            DatePickerTarget.END -> state.endDate ?: state.startDate
            DatePickerTarget.DUE -> state.dueDate ?: state.startDate
        }
        val selectableDates = remember(target, state.isNew, state.today, state.startDate) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = Instant.ofEpochMilli(utcTimeMillis)
                        .atZone(ZoneOffset.UTC)
                        .toLocalDate()
                    return when (target) {
                        DatePickerTarget.START -> !state.isNew || !date.isBefore(state.today)
                        DatePickerTarget.END, DatePickerTarget.DUE -> !date.isBefore(state.startDate)
                    }
                }
            }
        }
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = selectableDates,
        )
        DatePickerDialog(
            onDismissRequest = { dateField = null },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        when (target) {
                            DatePickerTarget.START -> viewModel.setStartDate(date)
                            DatePickerTarget.END -> viewModel.setEndDate(date)
                            DatePickerTarget.DUE -> viewModel.setDueDate(date)
                        }
                    }
                    dateField = null
                }) { Text(stringResource(R.string.action_confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { dateField = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        ) { DatePicker(pickerState) }
    }

    if (showRecurrenceSheet) {
        RecurrenceBottomSheet(
            selected = state.recurrenceType,
            onSelect = { type ->
                viewModel.setRecurrence(type)
                showRecurrenceSheet = false
            },
            onDismiss = { showRecurrenceSheet = false },
        )
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text(stringResource(R.string.dialog_discard_changes_title)) },
            text = { Text(stringResource(R.string.dialog_discard_changes_message)) },
            confirmButton = {
                TextButton(onClick = onBack) { Text(stringResource(R.string.action_discard)) }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text(stringResource(R.string.action_continue_editing))
                }
            },
        )
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.dialog_delete_todo_title)) },
            text = { Text(stringResource(R.string.dialog_delete_todo_message)) },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; viewModel.delete() }) {
                    Text(stringResource(R.string.action_delete_permanently))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
    if (showArchiveDialog) {
        AlertDialog(
            onDismissRequest = { showArchiveDialog = false },
            title = { Text(stringResource(R.string.dialog_archive_todo_title)) },
            text = { Text(stringResource(R.string.dialog_archive_todo_message, state.title)) },
            confirmButton = {
                TextButton(onClick = { showArchiveDialog = false; viewModel.archive() }) {
                    Text(stringResource(R.string.action_archive))
                }
            },
            dismissButton = {
                TextButton(onClick = { showArchiveDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
    if (showNotificationPermissionRationale) {
        AlertDialog(
            onDismissRequest = {
                showNotificationPermissionRationale = false
                viewModel.notificationPermissionRequestFinished()
            },
            title = { Text(stringResource(R.string.notification_permission_dialog_title)) },
            text = { Text(stringResource(R.string.notification_permission_dialog_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showNotificationPermissionRationale = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.notificationPermissionRequestFinished()
                    }
                }) {
                    Text(stringResource(R.string.action_continue))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showNotificationPermissionRationale = false
                    viewModel.notificationPermissionRequestFinished()
                }) {
                    Text(stringResource(R.string.action_not_now))
                }
            },
        )
    }
    if (showPastNotificationWarning) {
        AlertDialog(
            onDismissRequest = { showPastNotificationWarning = false },
            title = { Text(stringResource(R.string.todo_editor_past_notification_title)) },
            text = { Text(stringResource(R.string.todo_editor_past_notification_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showPastNotificationWarning = false
                    viewModel.save()
                }) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showPastNotificationWarning = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun DateField(
    state: TodoEditorUiState,
    value: LocalDate,
    @StringRes labelRes: Int,
    onClick: () -> Unit,
    isError: Boolean = false,
    displayValueOverride: String? = null,
) {
    val label = stringResource(labelRes)
    val displayValue = displayValueOverride ?: value.toDisplayDate()
    val fieldContentDescription = stringResource(
        R.string.content_description_field_value,
        label,
        displayValue,
    )
    Box(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            shape = MataCardLayout.InputShape,
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics { },
            label = { Text(label) },
            readOnly = true,
            isError = isError,
            colors = state.categoryInputColors(),
        )
        Box(
            Modifier
                .matchParentSize()
                .semantics {
                    contentDescription = fieldContentDescription
                }
                .mataClickablePointer()
                .clickable(role = Role.Button, onClick = onClick),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategorySelector(
    state: TodoEditorUiState,
    onSelect: (String?) -> Unit,
    onAddCategory: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedName = state.categories.firstOrNull { it.id == state.categoryId }?.name
        ?: stringResource(R.string.label_uncategorized)
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            shape = MataCardLayout.InputShape,
            readOnly = true,
            label = { Text(stringResource(R.string.label_category)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .mataClickablePointer()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            colors = state.categoryInputColors(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.label_uncategorized)) },
                onClick = { onSelect(null); expanded = false },
                modifier = Modifier.testTag(TODO_EDITOR_UNCATEGORIZED_MENU_TAG),
            )
            state.categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(category.name) },
                    onClick = { onSelect(category.id); expanded = false },
                    modifier = Modifier.testTag(todoEditorCategoryMenuTag(category.id)),
                )
            }
            HorizontalDivider()
            DropdownMenuItem(
                text = { Text(stringResource(R.string.action_add_category)) },
                onClick = {
                    expanded = false
                    onAddCategory()
                },
                modifier = Modifier.testTag(TODO_EDITOR_ADD_CATEGORY_TAG),
            )
        }
    }
}

@Composable
private fun RecurrenceSelector(state: TodoEditorUiState, onClick: () -> Unit) {
    val value = state.recurrenceType
    val label = stringResource(R.string.todo_editor_recurrence_label)
    val displayValue = recurrenceLabel(value)
    val fieldContentDescription = stringResource(
        R.string.content_description_field_value,
        label,
        displayValue,
    )
    Box(Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = displayValue,
            onValueChange = {},
            shape = MataCardLayout.InputShape,
            readOnly = true,
            label = { Text(label) },
            modifier = Modifier.fillMaxWidth().clearAndSetSemantics { },
            colors = state.categoryInputColors(),
        )
        Box(
            Modifier
                .matchParentSize()
                .semantics {
                    contentDescription = fieldContentDescription
                }
                .mataClickablePointer()
                .clickable(role = Role.Button, onClick = onClick),
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecurrenceBottomSheet(
    selected: RecurrenceType,
    onSelect: (RecurrenceType) -> Unit,
    onDismiss: () -> Unit,
) {
    val listState = rememberLazyListState()
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            stringResource(R.string.todo_editor_recurrence_sheet_title),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .mataPageKeyScroll(listState),
            state = listState,
        ) {
            items(RecurrenceType.entries) { type ->
                ListItem(
                    headlineContent = { Text(recurrenceLabel(type)) },
                    trailingContent = {
                        if (type == selected) Text(stringResource(R.string.label_completed))
                    },
                    modifier = Modifier.mataClickablePointer().clickable { onSelect(type) },
                )
                HorizontalDivider()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RecurrenceParameters(state: TodoEditorUiState, viewModel: TodoEditorViewModel) {
    when (state.recurrenceType) {
        RecurrenceType.SELECTED_WEEKDAYS -> {
            Text(stringResource(R.string.todo_editor_selected_weekdays_label))
            DayFilterSelector(state, viewModel, allowAll = false)
        }
        RecurrenceType.WEEKLY_COUNT -> {
            NumberSelector(
                state = state,
                value = state.periodWeeks,
                range = 1..52,
                label = stringResource(R.string.todo_editor_period_weeks_label),
                formatRes = R.string.todo_editor_week_count_format,
                onSelect = viewModel::setPeriodWeeks,
            )
            NumberSelector(
                state = state,
                value = state.weeklyCount,
                range = 1..(state.periodWeeks * 7),
                label = stringResource(R.string.todo_editor_weekly_count_label),
                formatRes = R.string.todo_editor_count_format,
                onSelect = viewModel::setWeeklyCount,
            )
            Text(stringResource(R.string.todo_editor_eligible_days_label))
            DayFilterSelector(state, viewModel, allowAll = true)
        }
        RecurrenceType.MONTHLY_DAY -> NumberSelector(
            state = state,
            value = state.monthlyDay,
            range = 1..31,
            label = stringResource(R.string.todo_editor_monthly_day_label),
            formatRes = R.string.todo_editor_day_count_format,
            onSelect = viewModel::setMonthlyDay,
        )
        RecurrenceType.MONTHLY_NTH_WEEKDAYS -> {
            Text(stringResource(R.string.todo_editor_monthly_nth_weekdays_label))
            (1..5).forEach { ordinal ->
                Text(
                    stringResource(R.string.todo_editor_ordinal_format, mataOrdinal(ordinal)),
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.padding(top = 8.dp),
                )
                FlowRow(
                    modifier = Modifier.focusGroup(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DayOfWeek.entries.forEach { dayOfWeek ->
                        FilterChip(
                            selected = state.monthlyNthWeekdays.any {
                                it.ordinal == ordinal && it.dayOfWeek == dayOfWeek
                            },
                            onClick = {
                                viewModel.toggleMonthlyNthWeekday(ordinal, dayOfWeek)
                            },
                            label = { Text(weekdayLabel(dayOfWeek)) },
                            modifier = Modifier.mataClickablePointer(),
                        )
                    }
                }
            }
            if (state.monthlyNthWeekdays.isEmpty()) {
                Text(
                    stringResource(R.string.error_todo_recurrence_rule_invalid),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
        RecurrenceType.EVERY_N_DAYS,
        RecurrenceType.AFTER_COMPLETION_DAYS,
        -> OutlinedTextField(
            value = state.intervalDaysInput,
            onValueChange = viewModel::setIntervalDays,
            shape = MataCardLayout.InputShape,
            label = { Text(stringResource(R.string.todo_editor_interval_days_label)) },
            suffix = { Text(stringResource(R.string.unit_day)) },
            singleLine = true,
            isError = state.intervalDaysInput.toIntOrNull() !in 1..999,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            colors = state.categoryInputColors(),
        )
        RecurrenceType.MONTHLY_COUNT -> NumberSelector(
            state = state,
            value = state.monthlyCount,
            range = 1..31,
            label = stringResource(R.string.todo_editor_monthly_count_label),
            formatRes = R.string.todo_editor_count_format,
            onSelect = viewModel::setMonthlyCount,
        )
        else -> Unit
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DayFilterSelector(
    state: TodoEditorUiState,
    viewModel: TodoEditorViewModel,
    allowAll: Boolean,
) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (allowAll) {
            FilterChip(
                selected = state.dayFilter == RecurrenceDayFilter.ALL,
                onClick = { viewModel.setDayFilter(RecurrenceDayFilter.ALL) },
                label = { Text(stringResource(R.string.todo_editor_day_filter_all)) },
                modifier = Modifier.mataClickablePointer(),
            )
        }
        FilterChip(
            selected = state.dayFilter == RecurrenceDayFilter.WEEKDAYS,
            onClick = { viewModel.setDayFilter(RecurrenceDayFilter.WEEKDAYS) },
            label = { Text(stringResource(R.string.todo_editor_day_filter_weekdays)) },
            modifier = Modifier.mataClickablePointer(),
        )
        FilterChip(
            selected = state.dayFilter == RecurrenceDayFilter.WEEKENDS_HOLIDAYS,
            onClick = { viewModel.setDayFilter(RecurrenceDayFilter.WEEKENDS_HOLIDAYS) },
            label = { Text(stringResource(R.string.todo_editor_day_filter_weekends_holidays)) },
            modifier = Modifier.mataClickablePointer(),
        )
        FilterChip(
            selected = state.dayFilter == RecurrenceDayFilter.CUSTOM ||
                (!allowAll && state.dayFilter == RecurrenceDayFilter.ALL),
            onClick = { viewModel.setDayFilter(RecurrenceDayFilter.CUSTOM) },
            label = { Text(stringResource(R.string.label_selected_weekdays)) },
            modifier = Modifier.mataClickablePointer(),
        )
    }
    FlowRow(
        modifier = Modifier.focusGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        DayOfWeek.entries.forEach { day ->
            FilterChip(
                selected = day in state.selectedWeekdays,
                onClick = { viewModel.toggleWeekday(day) },
                label = { Text(weekdayLabel(day)) },
                modifier = Modifier.mataClickablePointer(),
            )
        }
    }
    if (state.dayFilter == RecurrenceDayFilter.CUSTOM && state.selectedWeekdays.isEmpty()) {
        Text(
            stringResource(R.string.error_todo_recurrence_rule_invalid),
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NumberSelector(
    state: TodoEditorUiState,
    value: Int,
    range: IntRange,
    label: String,
    @StringRes formatRes: Int,
    onSelect: (Int) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = stringResource(formatRes, value),
            onValueChange = {},
            shape = MataCardLayout.InputShape,
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .mataClickablePointer()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            colors = state.categoryInputColors(),
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            range.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(formatRes, option)) },
                    onClick = { onSelect(option); expanded = false },
                )
            }
        }
    }
}

@Composable
internal fun TodoEditorUiState.categoryInputColors(): TextFieldColors {
    val colorIndex = categories.firstOrNull { it.id == categoryId }?.colorIndex
        ?: return OutlinedTextFieldDefaults.colors()
    val categoryColor = mataCategoryColor(colorIndex)
    return OutlinedTextFieldDefaults.colors(
        focusedBorderColor = categoryColor,
        unfocusedBorderColor = categoryColor,
    )
}

@Composable
private fun SchedulePreview(state: TodoEditorUiState) {
    Text(
        stringResource(R.string.todo_editor_schedule_preview_title),
        style = MaterialTheme.typography.titleMedium,
    )
    val todo = Todo(
        id = "",
        title = state.title,
        description = state.description,
        categoryId = state.categoryId,
        startDate = state.startDate,
        endDate = state.endDate.takeUnless { state.recurrenceType == RecurrenceType.ONCE },
        recurrenceRule = state.recurrenceRule,
        dueMinutes = state.dueMinutes,
        definitionRevision = 1,
        archivedAt = null,
        createdAt = 0,
        lastResolvedLogicalDate = state.lastResolvedLogicalDate,
    )
    val previewFrom = maxOf(state.today, state.startDate)
    if (todo.recurrenceRule.usesHolidayData() && !state.holidaySnapshot.holidaysEnabled) {
        Text(
            stringResource(R.string.holiday_disabled_english_description),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    if (state.recurrenceType.isCountBased) {
        val period = todo.recurrencePeriod(previewFrom, state.weekStart)
        if (period == null) {
            Text(stringResource(R.string.todo_editor_no_upcoming_dates))
        } else {
            val progress = RecurrenceProgress(
                period = period,
                completedCount = state.completedLogicalDates.count { date ->
                    date in period.startDate..period.endDate
                },
            )
            Text(
                stringResource(
                    R.string.todo_editor_count_preview_format,
                    period.startDate.toDisplayDate(),
                    period.endDate.toDisplayDate(),
                    period.requiredCount,
                    progress.completedCount,
                    progress.remainingCount,
                ),
                modifier = Modifier.testTag(TODO_EDITOR_COUNT_PREVIEW_TAG),
            )
        }
        if (state.recurrenceRule.usesHolidayData()) {
            HolidayDataStatus(state, setOf(previewFrom.year))
        }
    } else if (state.recurrenceType.isCompletionBased) {
        val nextDate = todo.nextCompletionScheduledDate()
        Text(
            nextDate?.toDisplayDate() ?: stringResource(R.string.todo_editor_no_upcoming_dates),
            modifier = Modifier.testTag(todoEditorFixedPreviewTag(0)),
        )
        Text(
            stringResource(R.string.todo_editor_completion_schedule_description),
            style = MaterialTheme.typography.bodySmall,
        )
    } else {
        val dates = if (state.recurrenceRule.isValid()) {
            todo.nextOccurrences(previewFrom, 3, state.holidaySnapshot.dates)
        } else {
            emptyList()
        }
        if (dates.isEmpty()) {
            Text(stringResource(R.string.todo_editor_no_upcoming_dates))
        } else {
            dates.forEachIndexed { index, date ->
                Text(
                    date.toDisplayDate(),
                    modifier = Modifier.testTag(todoEditorFixedPreviewTag(index)),
                )
            }
        }
        if (state.recurrenceRule.usesHolidayData()) {
            val previewYears = (dates.map { it.year } + previewFrom.year).toSet()
            HolidayDataStatus(state, previewYears)
            val scanEnd = dates.lastOrNull() ?: previewFrom.plusDays(30)
            if (
                state.recurrenceType == RecurrenceType.WEEKDAYS ||
                state.dayFilter == RecurrenceDayFilter.WEEKDAYS
            ) state.holidaySnapshot.namesByDate
                .asSequence()
                .filter { (date, _) ->
                    date in previewFrom..scanEnd && date.dayOfWeek.value <= 5 &&
                        !date.isBefore(todo.startDate) && todo.endDate?.let(date::isAfter) != true
                }
                .sortedBy { it.key }
                .take(3)
                .forEach { (date, name) ->
                    Text(
                        stringResource(
                            R.string.todo_editor_excluded_holiday_format,
                            date.toDisplayDate(),
                            name,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
        }
    }
}

@Composable
private fun HolidayDataStatus(state: TodoEditorUiState, previewYears: Set<Int>) {
    val previewStatuses = previewYears.map(state.holidaySnapshot::statusFor).toSet()
    val statusMessage = when {
        HolidayYearStatus.FETCHING in previewStatuses -> {
            if (previewYears.all(state.holidaySnapshot::isDefinitive)) {
                R.string.holiday_data_refreshing
            } else {
                R.string.holiday_data_loading
            }
        }
        HolidayYearStatus.FAILED_WITHOUT_CACHE in previewStatuses ->
            R.string.holiday_data_provisional
        HolidayYearStatus.UNAVAILABLE in previewStatuses -> R.string.holiday_data_unavailable
        previewYears.any { year ->
            state.holidaySnapshot.statusFor(year) == HolidayYearStatus.OUT_OF_RANGE &&
                !state.holidaySnapshot.isDefinitive(year)
        } -> R.string.holiday_data_out_of_range
        HolidayYearStatus.FAILED_WITH_CACHE in previewStatuses ->
            R.string.holiday_data_failed_with_cache
        HolidayYearStatus.AVAILABLE_STALE in previewStatuses -> R.string.holiday_data_stale
        else -> null
    }
    statusMessage?.let { messageRes ->
        Text(
            stringResource(messageRes),
            style = MaterialTheme.typography.bodySmall,
            color = if (
                HolidayYearStatus.FAILED_WITHOUT_CACHE in previewStatuses ||
                HolidayYearStatus.FAILED_WITH_CACHE in previewStatuses
            ) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
    }
}

@Composable
private fun DueTimeSelector(value: Int?, onChange: (Int?) -> Unit) {
    val context = LocalContext.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.todo_editor_due_time_label))
            Text(
                value?.let { stringResource(R.string.time_format, it / 60, it % 60) }
                    ?: stringResource(R.string.label_not_set),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = value != null,
            onCheckedChange = { checked ->
                if (!checked) {
                    onChange(null)
                } else {
                    TimePickerDialog(
                        context,
                        { _, hour, minute -> onChange(hour * 60 + minute) },
                        12,
                        0,
                        true,
                    ).show()
                }
            },
        )
        if (value != null) {
            TextButton(onClick = {
                TimePickerDialog(
                    context,
                    { _, hour, minute -> onChange(hour * 60 + minute) },
                    value / 60,
                    value % 60,
                    true,
                ).show()
            }) { Text(stringResource(R.string.action_change)) }
        }
    }
}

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
private fun LocalDate.toDisplayDate(): String = format(
    DateTimeFormatter.ofPattern(stringResource(R.string.date_pattern_full), mataDisplayLocale()),
)

internal const val TODO_EDITOR_UNCATEGORIZED_MENU_TAG = "todo-editor-category-uncategorized"
internal const val TODO_EDITOR_ADD_CATEGORY_TAG = "todo-editor-category-add"
internal const val TODO_EDITOR_TITLE_TAG = "todo-editor-title"
internal const val TODO_EDITOR_COUNT_PREVIEW_TAG = "todo-editor-count-preview"
internal const val TODO_EDITOR_CARRY_OVER_TAG = "todo-editor-carry-over"
internal fun todoEditorCategoryMenuTag(categoryId: String) = "todo-editor-category-$categoryId"
internal fun todoEditorFixedPreviewTag(index: Int) = "todo-editor-fixed-preview-$index"
