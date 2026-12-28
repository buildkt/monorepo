package com.buildkt.habittrack.feature.habitdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.Streak
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ModalBottomSheet
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import java.time.LocalDate
import java.time.ZoneId

@MviScreen(
    uiState = HabitDetailUiState::class,
    intent = HabitDetailIntent::class,
)
@Composable
fun HabitDetailPane(
    state: HabitDetailUiState,
    onIntent: (HabitDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument habitId: String = "",
) {
    // Also when the user comes back to the screen, perhaps on another day
    LifecycleEventEffect(event = Lifecycle.Event.ON_RESUME) { onIntent(HabitDetailIntent.Load(habitId = habitId)) }

    val snackbarHostState = remember { SnackbarHostState() }
    HabitDetailSnackbarEffect(
        snackbar = state.snackbar,
        habit = state.history?.habit,
        hostState = snackbarHostState,
        onIntent = onIntent,
    )

    ScreenScaffold(
        modifier = modifier,
        title = state.history?.habit?.name.orEmpty(),
        isLoading = state.history == null && state.loadError == null,
        onBackClicked = { onIntent(HabitDetailIntent.NavigateBack) },
        actions = { if (state.history != null && state.loadError == null) HabitActions(onIntent = onIntent) },
        snackbarHostState = snackbarHostState,
    ) {
        if (state.loadError != null) {
            ErrorState(
                title = stringResource(id = R.string.habittrack_habit_detail_error_state_title),
                description = state.loadError.asString(),
                onRetryClick = { onIntent(HabitDetailIntent.Load(habitId = habitId)) },
                icon = Icons.Outlined.ErrorOutline,
            )
        } else if (state.history != null) {
            HabitHistoryContent(state = state, history = state.history, onIntent = onIntent)
        }
    }

    if (state.editor != null && state.history != null) {
        EntryEditorSheet(state = state.editor, habit = state.history.habit, onIntent = onIntent)
    }

    if (state.deletion != HabitDeletion.NONE && state.history != null) {
        DeleteHabitDialog(
            habit = state.history.habit,
            isDeleting = state.deletion == HabitDeletion.DELETING,
            onIntent = onIntent,
        )
    }
}

@Composable
private fun HabitActions(onIntent: (HabitDetailIntent) -> Unit) {
    IconButton(onClick = { onIntent(HabitDetailIntent.EditHabit) }) {
        Icon(
            imageVector = Icons.Outlined.Edit,
            contentDescription = stringResource(
                id = R.string.habittrack_habit_detail_edit_habit_button_content_description
            ),
        )
    }
    IconButton(onClick = { onIntent(HabitDetailIntent.DeleteHabitClicked) }) {
        Icon(
            imageVector = Icons.Outlined.Delete,
            contentDescription = stringResource(
                id = R.string.habittrack_habit_detail_delete_habit_button_content_description
            ),
        )
    }
}

@Composable
private fun HabitHistoryContent(
    state: HabitDetailUiState,
    history: HabitHistory,
    onIntent: (HabitDetailIntent) -> Unit,
) {
    val habit = history.habit

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(all = MaterialTheme.spacers.medium),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
    ) {
        item(key = "streaks") { Streaks(streak = history.streak) }

        item(key = "chart") {
            HistoryCard(state = state, history = history, onIntent = onIntent)
        }

        item(key = "day") {
            DayHeader(
                habit = habit,
                day = state.selectedDay,
                days = state.chartDays,
                today = history.today,
                onDaySelected = { onIntent(HabitDetailIntent.DaySelected(it)) },
            )
        }

        if (state.entries?.isEmpty() == true) {
            item(key = "empty") {
                Text(
                    text = stringResource(id = R.string.habittrack_habit_detail_no_entries_message),
                    style = TextStyle.BodySubtle,
                    maxLines = 2,
                )
            }
        }

        items(items = state.entries.orEmpty(), key = { it.id }) { entry ->
            EntryRow(
                habit = habit,
                entry = entry,
                onClick = { onIntent(HabitDetailIntent.EntryClicked(entry)) },
                onDelete = { onIntent(HabitDetailIntent.EntryDeleted(entry)) },
            )
        }

        item(key = "add") {
            Button(
                onClick = { onIntent(HabitDetailIntent.AddEntry) },
                text = stringResource(id = R.string.habittrack_habit_detail_add_entry_button_label),
                modifier = Modifier.fillMaxWidth(),
                style = ButtonStyle.Outlined,
            )
        }
    }
}

@Composable
private fun Streaks(streak: Streak) {
    Row(horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)) {
        StreakCard(
            title = stringResource(id = R.string.habittrack_habit_detail_current_streak_label),
            days = streak.current,
            modifier = Modifier.weight(weight = 1f),
        )
        StreakCard(
            title = stringResource(id = R.string.habittrack_habit_detail_best_streak_label),
            days = streak.best,
            modifier = Modifier.weight(weight = 1f),
        )
    }
}

@Composable
private fun StreakCard(title: String, days: Int, modifier: Modifier = Modifier) {
    // Read as one: "Current streak, 3 days"
    Card(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Column(modifier = Modifier.padding(all = MaterialTheme.spacers.medium)) {
            Text(text = title, style = TextStyle.BodySubtle, maxLines = 2)
            Text(
                text = pluralStringResource(id = R.plurals.habittrack_habit_detail_streak_days_text, days, days),
                style = TextStyle.Title,
            )
        }
    }
}

@Composable
private fun HistoryCard(
    state: HabitDetailUiState,
    history: HabitHistory,
    onIntent: (HabitDetailIntent) -> Unit,
) {
    Card {
        Column(
            modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
        ) {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                HistoryRange.entries.forEachIndexed { index, range ->
                    SegmentedButton(
                        selected = range == state.range,
                        onClick = { onIntent(HabitDetailIntent.RangeSelected(range)) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = HistoryRange.entries.size),
                        label = {
                            Text(
                                text = pluralStringResource(
                                    id = R.plurals.habittrack_habit_detail_range_button_label,
                                    range.days,
                                    range.days,
                                ),
                                style = TextStyle.Label,
                                color = LocalContentColor.current,
                            )
                        },
                    )
                }
            }
            HistoryChart(
                habit = history.habit,
                days = state.chartDays,
                today = history.today,
                selectedDate = state.selectedDate,
                onDaySelected = { onIntent(HabitDetailIntent.DaySelected(it)) },
            )
            Text(
                text = stringResource(id = R.string.habittrack_habit_detail_chart_caption),
                style = TextStyle.Label,
                maxLines = 2,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryEditorSheet(state: EntryEditorUiState, habit: Habit, onIntent: (HabitDetailIntent) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onIntent(HabitDetailIntent.EntryEditorDismissed) },
        // Never half open: the keyboard would cover the form
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        EntryEditorForm(
            state = state,
            habit = habit,
            onTextChanged = { onIntent(HabitDetailIntent.EntryTextChanged(it)) },
            onSave = { onIntent(HabitDetailIntent.EntrySaved) },
        )
    }
}

@Composable
private fun DeleteHabitDialog(habit: Habit, isDeleting: Boolean, onIntent: (HabitDetailIntent) -> Unit) {
    AlertDialog(
        onDismissRequest = { if (!isDeleting) onIntent(HabitDetailIntent.DeleteHabitDismissed) },
        title = {
            Text(
                text = stringResource(id = R.string.habittrack_habit_detail_delete_habit_dialog_title, habit.name),
                style = TextStyle.Title,
                maxLines = 3,
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.habittrack_habit_detail_delete_habit_dialog_message),
                maxLines = 5,
            )
        },
        confirmButton = {
            Button(
                onClick = { onIntent(HabitDetailIntent.DeleteHabitConfirmed) },
                text = stringResource(id = R.string.habittrack_habit_detail_delete_habit_confirm_button_label),
                style = ButtonStyle.Text,
                enabled = !isDeleting,
            )
        },
        dismissButton = {
            Button(
                onClick = { onIntent(HabitDetailIntent.DeleteHabitDismissed) },
                text = stringResource(id = R.string.habittrack_habit_detail_delete_habit_cancel_button_label),
                style = ButtonStyle.Text,
                enabled = !isDeleting,
            )
        },
    )
}

/** Shows [snackbar]. A newer one replaces it at once, so *Undo* is always about the last entry deleted. */
@Composable
private fun HabitDetailSnackbarEffect(
    snackbar: HabitDetailSnackbar?,
    habit: Habit?,
    hostState: SnackbarHostState,
    onIntent: (HabitDetailIntent) -> Unit,
) {
    // Resolve the texts here: stringResource can't be called inside LaunchedEffect
    val message = when (snackbar) {
        is HabitDetailSnackbar.EntryDeleted -> stringResource(
            id = R.string.habittrack_habit_detail_entry_deleted_message,
            habit?.format(snackbar.entry.amount).orEmpty(),
        )
        is HabitDetailSnackbar.Failed -> snackbar.error.asString()
        null -> null
    }
    val undoLabel = stringResource(id = R.string.habittrack_habit_detail_undo_button_label)

    LaunchedEffect(snackbar) {
        if (snackbar == null || message == null) return@LaunchedEffect

        val result = hostState.showSnackbar(
            message = message,
            actionLabel = undoLabel.takeIf { snackbar is HabitDetailSnackbar.EntryDeleted },
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed && snackbar is HabitDetailSnackbar.EntryDeleted) {
            onIntent(HabitDetailIntent.UndoEntryDeleted(entry = snackbar.entry))
        } else {
            onIntent(HabitDetailIntent.SnackbarDismissed(snackbar))
        }
    }
}

@Composable
internal fun AppError.asString(): String = stringResource(
    id = when ((this as? AppError.Local)?.type) {
        AppError.LocalType.DISK_FULL -> R.string.habittrack_habit_detail_disk_full_error_message
        AppError.LocalType.NOT_FOUND -> R.string.habittrack_habit_detail_not_found_error_message
        else -> R.string.habittrack_habit_detail_unknown_error_message
    }
)

private val PreviewToday = LocalDate.of(2026, 3, 8)

private val PreviewHabit = Habit(
    id = "water",
    name = "Water",
    icon = HabitIcon.WATER,
    type = HabitType.VOLUME,
    unitLabel = null,
    dailyGoal = 2_000,
    quickAddAmounts = listOf(250, 500),
)

/** A month of it, with a goal that was raised two days ago. */
private val PreviewHistory = HabitHistory(
    habit = PreviewHabit,
    today = PreviewToday,
    days = (29 downTo 0).map { daysAgo ->
        HabitDay(
            date = PreviewToday.minusDays(daysAgo.toLong()),
            total = listOf(1_250L, 2_250L, 2_000L, 1_500L, 1_750L, 0L, 900L, 1_600L)[daysAgo % 8],
            goal = if (daysAgo <= 2) 2_000 else 1_500,
        )
    },
)

private val PreviewEntries = listOf(9 to 500L, 8 to 250L, 7 to 500L).map { (hour, amount) ->
    HabitEntry(
        id = "entry-$hour",
        habitId = PreviewHabit.id,
        amount = amount,
        date = PreviewToday,
        loggedAt = PreviewToday.atTime(hour, 30).atZone(ZoneId.systemDefault()).toInstant(),
    )
}

@PreviewLightDark
@Composable
private fun HabitDetailPanePreview_Week() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        HabitDetailPane(
            state = HabitDetailUiState(
                history = PreviewHistory,
                selectedDate = PreviewToday,
                entries = PreviewEntries,
            ),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun HabitDetailPanePreview_Month() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        HabitDetailPane(
            state = HabitDetailUiState(
                history = PreviewHistory,
                range = HistoryRange.MONTH,
                selectedDate = PreviewToday.minusDays(5),
                entries = emptyList(),
            ),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun HabitDetailPanePreview_Error() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        HabitDetailPane(
            state = HabitDetailUiState(loadError = AppError.Local(type = AppError.LocalType.IO_ERROR)),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun EntryEditorFormPreview_Edit() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        Surface {
            EntryEditorForm(
                state = EntryEditorUiState(
                    date = PreviewToday.minusDays(1),
                    entry = PreviewEntries.first(),
                    text = "500",
                ),
                habit = PreviewHabit,
                onTextChanged = {},
                onSave = {},
            )
        }
    }
}
