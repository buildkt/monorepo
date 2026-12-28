package com.buildkt.habittrack.feature.timer

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.buildkt.habittrack.domain.ActiveTimer
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import java.time.Duration
import java.time.Instant
import java.time.LocalDate

@MviScreen(
    uiState = TimerUiState::class,
    intent = TimerIntent::class,
)
@Composable
fun TimerPane(
    state: TimerUiState,
    onIntent: (TimerIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument habitId: String = "",
) {
    LifecycleEventEffect(event = Lifecycle.Event.ON_START) { onIntent(TimerIntent.Load(habitId = habitId)) }
    LifecycleEventEffect(event = Lifecycle.Event.ON_STOP) {
        onIntent(TimerIntent.Load(habitId = habitId, isVisible = false))
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessage = state.actionError?.asString()
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(message = errorMessage, duration = SnackbarDuration.Long)
            onIntent(TimerIntent.ActionErrorDismissed)
        }
    }

    ScreenScaffold(
        modifier = modifier,
        title = state.session?.habit?.name.orEmpty(),
        isLoading = state.session == null && state.loadError == null,
        onBackClicked = { onIntent(TimerIntent.NavigateBack) },
        snackbarHostState = snackbarHostState,
    ) {
        if (state.loadError != null) {
            ErrorState(
                title = stringResource(id = R.string.habittrack_timer_error_state_title),
                description = state.loadError.asString(),
                onRetryClick = { onIntent(TimerIntent.Load(habitId = habitId)) },
                icon = Icons.Outlined.ErrorOutline,
            )
        } else if (state.session != null) {
            TimerContent(session = state.session, isEnding = state.isEnding, onIntent = onIntent)
        }
    }

    if (state.isConfirmingDiscard) DiscardDialog(onIntent = onIntent)
}

@Composable
private fun TimerContent(session: TimerSession, isEnding: Boolean, onIntent: (TimerIntent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(state = rememberScrollState())
            .padding(all = MaterialTheme.spacers.medium),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.large, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ElapsedTime(session = session)
        GoalProgress(session = session)
        TimerButtons(session = session, isEnding = isEnding, onIntent = onIntent)
    }
}

/** The session's time, in a ring that fills up to the daily goal. */
@Composable
private fun ElapsedTime(session: TimerSession) {
    val elapsed = DateUtils.formatElapsedTime(session.elapsedSeconds)
    val description = stringResource(id = R.string.habittrack_timer_elapsed_content_description, elapsed)

    Box(contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            progress = { session.progress },
            modifier = Modifier.size(size = 240.dp).clearAndSetSemantics {}, // The text below the ring says it
            strokeWidth = 12.dp,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = elapsed,
                modifier = Modifier.semantics { contentDescription = description },
                style = TextStyle.Display,
            )
            if (session.timer?.isRunning == false) {
                Text(text = stringResource(id = R.string.habittrack_timer_paused_text), style = TextStyle.BodySubtle)
            }
        }
    }
}

/** The day's total, with this session, against the daily goal. */
@Composable
private fun GoalProgress(session: TimerSession) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(
                id = R.string.habittrack_timer_progress_text,
                formatDuration(session.totalSeconds),
                formatDuration(session.habit.dailyGoal),
            ),
            maxLines = 2,
        )
        if (session.isGoalMet) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = stringResource(id = R.string.habittrack_timer_goal_met_icon_content_description),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun TimerButtons(session: TimerSession, isEnding: Boolean, onIntent: (TimerIntent) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (session.timer == null) {
            Button(
                onClick = { onIntent(TimerIntent.Start) },
                text = stringResource(id = R.string.habittrack_timer_start_button_label),
                modifier = Modifier.fillMaxWidth(),
            )
        } else {
            Button(
                onClick = { onIntent(TimerIntent.Finish) },
                text = stringResource(id = R.string.habittrack_timer_finish_button_label),
                modifier = Modifier.fillMaxWidth(),
                enabled = !isEnding && session.elapsedSeconds > 0,
            )
            Button(
                onClick = { onIntent(if (session.timer.isRunning) TimerIntent.Pause else TimerIntent.Start) },
                text = stringResource(
                    id = if (session.timer.isRunning) {
                        R.string.habittrack_timer_pause_button_label
                    } else {
                        R.string.habittrack_timer_resume_button_label
                    }
                ),
                modifier = Modifier.fillMaxWidth(),
                style = ButtonStyle.Outlined,
                enabled = !isEnding,
            )
            Button(
                onClick = { onIntent(TimerIntent.Discard) },
                text = stringResource(id = R.string.habittrack_timer_discard_button_label),
                style = ButtonStyle.Text,
                enabled = !isEnding,
            )
            if (session.timer.isRunning) {
                Text(
                    text = stringResource(id = R.string.habittrack_timer_background_message),
                    style = TextStyle.BodySubtle,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                )
            }
        }
    }
}

@Composable
private fun DiscardDialog(onIntent: (TimerIntent) -> Unit) {
    AlertDialog(
        onDismissRequest = { onIntent(TimerIntent.DiscardDismissed) },
        title = {
            Text(
                text = stringResource(id = R.string.habittrack_timer_discard_dialog_title),
                style = TextStyle.Title,
                maxLines = 3,
            )
        },
        text = { Text(text = stringResource(id = R.string.habittrack_timer_discard_dialog_message), maxLines = 5) },
        confirmButton = {
            Button(
                onClick = { onIntent(TimerIntent.DiscardConfirmed) },
                text = stringResource(id = R.string.habittrack_timer_discard_button_label),
                style = ButtonStyle.Text,
            )
        },
        dismissButton = {
            Button(
                onClick = { onIntent(TimerIntent.DiscardDismissed) },
                text = stringResource(id = R.string.habittrack_timer_discard_cancel_button_label),
                style = ButtonStyle.Text,
            )
        },
    )
}

@Composable
private fun AppError.asString(): String = stringResource(
    id = when ((this as? AppError.Local)?.type) {
        AppError.LocalType.DISK_FULL -> R.string.habittrack_timer_disk_full_error_message
        AppError.LocalType.NOT_FOUND -> R.string.habittrack_timer_not_found_error_message
        else -> R.string.habittrack_timer_unknown_error_message
    }
)

/** A session of 7:32, with 5 minutes already logged that day. */
private val PreviewSession = TimerSession(
    habit = Habit(
        id = "meditation",
        name = "Meditation",
        icon = HabitIcon.MEDITATION,
        type = HabitType.DURATION,
        unitLabel = null,
        dailyGoal = 1_200,
        quickAddAmounts = emptyList(),
    ),
    timer = ActiveTimer(
        entryId = "entry",
        habitId = "meditation",
        date = LocalDate.of(2026, 3, 8),
        accumulated = Duration.ZERO,
        runningSince = Instant.EPOCH,
    ),
    elapsedSeconds = 452,
    loggedSeconds = 300,
)

@PreviewLightDark
@Composable
private fun TimerPanePreview_Running() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        TimerPane(state = TimerUiState(session = PreviewSession), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun TimerPanePreview_PausedPastGoal() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        TimerPane(
            state = TimerUiState(
                session = PreviewSession.copy(
                    timer = PreviewSession.timer?.copy(runningSince = null),
                    elapsedSeconds = 3_723,
                ),
            ),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun TimerPanePreview_Error() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        TimerPane(
            state = TimerUiState(loadError = AppError.Local(type = AppError.LocalType.NOT_FOUND)),
            onIntent = {},
        )
    }
}
