package com.buildkt.habittrack.feature.progress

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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.accessibility.accessibilityHeading
import com.buildkt.material3.accessibility.accessibilityLivePolite
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import java.time.LocalDate

@MviScreen(
    uiState = ProgressUiState::class,
    intent = ProgressIntent::class,
)
@Composable
fun ProgressPane(
    state: ProgressUiState,
    onIntent: (ProgressIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Also when the user comes back to the screen, perhaps on another day
    LifecycleEventEffect(event = Lifecycle.Event.ON_RESUME) { onIntent(ProgressIntent.WeekChanged(state.weeksAgo)) }

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.habittrack_progress_screen_title),
        isLoading = state.week == null && state.loadError == null,
    ) {
        if (state.loadError != null) {
            ErrorState(
                title = stringResource(id = R.string.habittrack_progress_error_state_title),
                description = state.loadError.asString(),
                onRetryClick = { onIntent(ProgressIntent.WeekChanged(state.weeksAgo)) },
                icon = Icons.Outlined.ErrorOutline,
            )
        } else if (state.week != null) {
            if (state.week.habits.isEmpty()) {
                EmptyState(
                    title = stringResource(id = R.string.habittrack_progress_empty_state_title),
                    description = stringResource(id = R.string.habittrack_progress_empty_state_description),
                    icon = Icons.Outlined.TaskAlt,
                )
            } else {
                WeekContent(week = state.week, weeksAgo = state.weeksAgo, onIntent = onIntent)
            }
        }
    }
}

@Composable
private fun WeekContent(week: ProgressWeek, weeksAgo: Int, onIntent: (ProgressIntent) -> Unit) {
    Column(modifier = Modifier.fillMaxSize()) {
        WeekHeader(
            week = week,
            weeksAgo = weeksAgo,
            onWeekChanged = { onIntent(ProgressIntent.WeekChanged(it)) },
        )
        // Above the list, so the dates stay in sight. The cards' own padding keeps the columns aligned.
        DayLabels(days = week.days, modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium))
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(all = MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
        ) {
            items(items = week.habits, key = { it.habit.id }) { habit ->
                HabitWeekCard(
                    week = habit,
                    today = week.today,
                    onClick = { onIntent(ProgressIntent.HabitSelected(habitId = habit.habit.id)) },
                )
            }
        }
    }
}

@Composable
private fun WeekHeader(week: ProgressWeek, weeksAgo: Int, onWeekChanged: (weeksAgo: Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = MaterialTheme.spacers.medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = { onWeekChanged(weeksAgo + 1) }) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = stringResource(
                    id = R.string.habittrack_progress_previous_week_button_content_description
                ),
            )
        }
        Column(
            // Announces the new week after it changes
            modifier = Modifier.weight(weight = 1f).accessibilityLivePolite(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = week.formatDates(),
                modifier = Modifier.accessibilityHeading(),
                style = TextStyle.Title,
                maxLines = 2,
                textAlign = TextAlign.Center,
            )
            if (week.today in week.days) {
                Text(
                    text = stringResource(id = R.string.habittrack_progress_this_week_label),
                    style = TextStyle.BodySubtle,
                )
            }
        }
        IconButton(onClick = { onWeekChanged(weeksAgo - 1) }, enabled = weeksAgo > 0) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = stringResource(
                    id = R.string.habittrack_progress_next_week_button_content_description
                ),
            )
        }
    }
}

/** The weekday and date of each column. TalkBack reads the days in the cards. */
@Composable
private fun DayLabels(days: List<LocalDate>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MaterialTheme.spacers.medium)
            .padding(top = MaterialTheme.spacers.small)
            .clearAndSetSemantics {},
    ) {
        days.forEach { day ->
            Column(modifier = Modifier.weight(weight = 1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = day.formatWeekday(), style = TextStyle.Label)
                Text(text = day.formatDayOfMonth(), style = TextStyle.Label)
            }
        }
    }
}

@Composable
private fun AppError.asString(): String = stringResource(
    id = if (this is AppError.Local && type == AppError.LocalType.DISK_FULL) {
        R.string.habittrack_progress_disk_full_error_message
    } else {
        R.string.habittrack_progress_unknown_error_message
    }
)

private val PreviewToday = LocalDate.of(2026, 3, 6)

/** A habit with these totals from Monday on, in percent of its goal, or `null` before its first goal. */
private fun previewWeek(name: String, vararg percents: Long?) = HabitWeek(
    habit = Habit(
        id = name,
        name = name,
        icon = HabitIcon.OTHER,
        type = HabitType.NUMBER,
        unitLabel = null,
        dailyGoal = 100,
        quickAddAmounts = emptyList(),
    ),
    days = List(7) { index ->
        HabitDay(
            date = LocalDate.of(2026, 3, 2).plusDays(index.toLong()),
            total = percents.getOrNull(index) ?: 0,
            goal = 100L.takeIf { index >= percents.size || percents[index] != null },
        )
    },
)

private val PreviewWeek = ProgressWeek(
    days = List(7) { LocalDate.of(2026, 3, 2).plusDays(it.toLong()) },
    today = PreviewToday,
    habits = listOf(
        previewWeek("Water", 100, 120, 60, 100, 25),
        previewWeek("Meditation", 0, 100, 0, 50, 0),
        previewWeek("Reading", null, null, 100, 100, 100),
    ),
)

@PreviewLightDark
@Composable
private fun ProgressPanePreview_ThisWeek() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        ProgressPane(state = ProgressUiState(week = PreviewWeek), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun ProgressPanePreview_LastYear() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        ProgressPane(
            state = ProgressUiState(weeksAgo = 52, week = PreviewWeek.copy(today = PreviewToday.plusWeeks(52))),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun ProgressPanePreview_Empty() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        ProgressPane(state = ProgressUiState(week = PreviewWeek.copy(habits = emptyList())), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun ProgressPanePreview_Error() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        ProgressPane(
            state = ProgressUiState(loadError = AppError.Local(type = AppError.LocalType.IO_ERROR)),
            onIntent = {},
        )
    }
}
