package com.buildkt.habittrack.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.FloatingActionButton
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ModalBottomSheet
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@MviScreen(
    uiState = TodayUiState::class,
    intent = TodayIntent::class,
)
@Composable
fun TodayPane(
    state: TodayUiState,
    onIntent: (TodayIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Also when the user comes back to the app, perhaps on another day
    LifecycleEventEffect(event = Lifecycle.Event.ON_RESUME) { onIntent(TodayIntent.Load) }

    val snackbarHostState = remember { SnackbarHostState() }
    TodaySnackbarEffect(snackbar = state.snackbar, hostState = snackbarHostState, onIntent = onIntent)

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.habittrack_today_screen_title),
        isLoading = state.habits == null && state.loadError == null,
        actions = {
            IconButton(onClick = { onIntent(TodayIntent.OpenSettings) }) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(
                        id = R.string.habittrack_today_settings_button_content_description
                    ),
                )
            }
        },
        floatingActionButton = {
            if (state.habits != null && state.loadError == null) {
                FloatingActionButton(onClick = { onIntent(TodayIntent.AddHabit) }) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = stringResource(
                            id = R.string.habittrack_today_add_habit_button_content_description
                        ),
                    )
                }
            }
        },
        snackbarHostState = snackbarHostState,
    ) {
        when {
            state.loadError != null -> ErrorState(
                title = stringResource(id = R.string.habittrack_today_error_state_title),
                description = state.loadError.asString(),
                onRetryClick = { onIntent(TodayIntent.Load) },
                icon = Icons.Outlined.ErrorOutline,
            )

            state.habits.isNullOrEmpty() -> EmptyState(
                title = stringResource(id = R.string.habittrack_today_empty_state_title),
                description = stringResource(id = R.string.habittrack_today_empty_state_description),
                icon = Icons.Outlined.TaskAlt,
            )

            else -> HabitList(habits = state.habits, onIntent = onIntent)
        }
    }

    if (state.otherAmount != null) {
        OtherAmountSheet(state = state.otherAmount, onIntent = onIntent)
    }
}

@Composable
private fun HabitList(habits: List<HabitUiState>, onIntent: (TodayIntent) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = MaterialTheme.spacers.medium,
            top = MaterialTheme.spacers.medium,
            end = MaterialTheme.spacers.medium,
            bottom = 88.dp, // So the last card can scroll clear of the add button
        ),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
    ) {
        items(items = habits, key = { it.habit.id }) { habit ->
            HabitCard(
                state = habit,
                onClick = { onIntent(TodayIntent.HabitSelected(habitId = habit.habit.id)) },
                onQuickAdd = { amount -> onIntent(TodayIntent.QuickAdd(habitId = habit.habit.id, amount = amount)) },
                onOtherAmountClicked = { onIntent(TodayIntent.OtherAmountClicked(habitId = habit.habit.id)) },
                onStartTimer = { onIntent(TodayIntent.StartTimer(habitId = habit.habit.id)) },
                onOpenTimer = { onIntent(TodayIntent.OpenTimer(habitId = habit.habit.id)) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OtherAmountSheet(state: OtherAmountUiState, onIntent: (TodayIntent) -> Unit) {
    ModalBottomSheet(
        onDismissRequest = { onIntent(TodayIntent.OtherAmountDismissed) },
        // Never half open: the keyboard would cover the form
        sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
        ),
    ) {
        OtherAmountForm(
            state = state,
            onTextChanged = { onIntent(TodayIntent.OtherAmountChanged(it)) },
            onSave = { onIntent(TodayIntent.OtherAmountSaved) },
        )
    }
}

/** Shows [snackbar]. A newer one replaces it at once, so *Undo* is always about the last amount logged. */
@Composable
private fun TodaySnackbarEffect(
    snackbar: TodaySnackbar?,
    hostState: SnackbarHostState,
    onIntent: (TodayIntent) -> Unit,
) {
    // Resolve the texts here: stringResource can't be called inside LaunchedEffect
    val message = when (snackbar) {
        is TodaySnackbar.Logged -> stringResource(
            id = R.string.habittrack_today_logged_message,
            snackbar.habit.format(snackbar.amount),
            snackbar.habit.name,
        )
        is TodaySnackbar.Failed -> snackbar.error.asString()
        null -> null
    }
    val undoLabel = stringResource(id = R.string.habittrack_today_undo_button_label)

    LaunchedEffect(snackbar) {
        if (snackbar == null || message == null) return@LaunchedEffect

        val result = hostState.showSnackbar(
            message = message,
            actionLabel = undoLabel.takeIf { snackbar is TodaySnackbar.Logged },
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed && snackbar is TodaySnackbar.Logged) {
            onIntent(TodayIntent.UndoLastEntry(entryId = snackbar.entryId))
        } else {
            onIntent(TodayIntent.SnackbarDismissed(snackbar))
        }
    }
}

@Composable
internal fun AppError.asString(): String = when (this) {
    is AppError.Local -> when (type) {
        AppError.LocalType.DISK_FULL -> stringResource(id = R.string.habittrack_today_disk_full_error_message)
        AppError.LocalType.IO_ERROR,
        AppError.LocalType.CONSTRAINT_VIOLATION,
        AppError.LocalType.NOT_FOUND -> stringResource(id = R.string.habittrack_today_unknown_error_message)
    }
    is AppError.ValidationError,
    is AppError.Unknown -> stringResource(id = R.string.habittrack_today_unknown_error_message)
}

private val PreviewHabits = listOf(
    HabitUiState(
        habit = Habit(
            id = "water",
            name = "Water",
            icon = HabitIcon.WATER,
            type = HabitType.VOLUME,
            unitLabel = null,
            dailyGoal = 2_000,
            quickAddAmounts = listOf(250, 500),
        ),
        total = 1_250,
    ),
    HabitUiState(
        habit = Habit(
            id = "meditation",
            name = "Meditation",
            icon = HabitIcon.MEDITATION,
            type = HabitType.DURATION,
            unitLabel = null,
            dailyGoal = 600,
            quickAddAmounts = listOf(300, 600),
        ),
        total = 0,
        timer = TimerStatus.READY,
    ),
    HabitUiState(
        habit = Habit(
            id = "fruit",
            name = "Fruit",
            icon = HabitIcon.FRUIT,
            type = HabitType.NUMBER,
            unitLabel = "pieces",
            dailyGoal = 300,
            quickAddAmounts = listOf(100),
        ),
        total = 350,
    ),
)

@PreviewLightDark
@Composable
private fun TodayPanePreview_Habits() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        TodayPane(state = TodayUiState(habits = PreviewHabits), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun TodayPanePreview_TimerRunning() {
    val habits = PreviewHabits.map { habit -> habit.copy(timer = TimerStatus.RUNNING.takeIf { habit.timer != null }) }
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        TodayPane(state = TodayUiState(habits = habits), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun TodayPanePreview_Forest() {
    ExtendedMaterialTheme(palette = ColorPalettes.Forest) {
        TodayPane(state = TodayUiState(habits = PreviewHabits), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun TodayPanePreview_Sunset() {
    ExtendedMaterialTheme(palette = ColorPalettes.Sunset) {
        TodayPane(state = TodayUiState(habits = PreviewHabits), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun TodayPanePreview_Lavender() {
    ExtendedMaterialTheme(palette = ColorPalettes.Lavender) {
        TodayPane(state = TodayUiState(habits = PreviewHabits), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun TodayPanePreview_Empty() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        TodayPane(state = TodayUiState(habits = emptyList()), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun TodayPanePreview_Error() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        TodayPane(
            state = TodayUiState(loadError = AppError.Local(type = AppError.LocalType.IO_ERROR)),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun OtherAmountFormPreview_Invalid() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        Surface {
            OtherAmountForm(
                state = OtherAmountUiState(
                    habit = PreviewHabits.first().habit,
                    text = "0",
                    error = AppError.ValidationError.AmountNotPositive,
                ),
                onTextChanged = {},
                onSave = {},
            )
        }
    }
}
