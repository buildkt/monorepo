package com.buildkt.habittrack.feature.habitdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.material3.accessibility.accessibilityHeading
import com.buildkt.material3.accessibility.accessibilityLivePolite
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import java.time.LocalDate

/** The selected day and its total. The arrows reach every day in the chart, where the bars of a month are narrow. */
@Composable
internal fun DayHeader(
    habit: Habit,
    day: HabitDay?,
    days: List<HabitDay>,
    today: LocalDate,
    onDaySelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (day == null) return

    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = { onDaySelected(day.date.minusDays(1)) },
            enabled = day.date > days.first().date,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = stringResource(
                    id = R.string.habittrack_habit_detail_previous_day_button_content_description
                ),
            )
        }
        Column(
            // Announces the new day and total after either changes
            modifier = Modifier.weight(weight = 1f).accessibilityLivePolite(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = day.date.formatDay(today),
                modifier = Modifier.accessibilityHeading(),
                style = TextStyle.Title,
                maxLines = 2,
                textAlign = TextAlign.Center,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.extraSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = habit.formatTotal(day), maxLines = 2, textAlign = TextAlign.Center)
                if (day.isGoalMet) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = stringResource(
                            id = R.string.habittrack_habit_detail_goal_met_icon_content_description
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        IconButton(onClick = { onDaySelected(day.date.plusDays(1)) }, enabled = day.date < today) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = stringResource(
                    id = R.string.habittrack_habit_detail_next_day_button_content_description
                ),
            )
        }
    }
}

/** One logged amount. Tapping it edits it. */
@Composable
internal fun EntryRow(
    habit: Habit,
    entry: HabitEntry,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val amount = habit.format(entry.amount)

    Card(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(
            modifier = Modifier.padding(
                start = MaterialTheme.spacers.medium,
                top = MaterialTheme.spacers.small,
                bottom = MaterialTheme.spacers.small,
                end = MaterialTheme.spacers.extraSmall,
            ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(weight = 1f)) {
                Text(text = amount, maxLines = 2)
                Text(text = entry.formatLoggedAt(), style = TextStyle.BodySubtle)
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(
                        id = R.string.habittrack_habit_detail_delete_entry_button_content_description,
                        amount,
                    ),
                )
            }
        }
    }
}

/** The content of the sheet that adds or edits an entry. */
@Composable
internal fun EntryEditorForm(
    state: EntryEditorUiState,
    habit: Habit,
    onTextChanged: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        // Focusing from here puts the cursor before an existing amount, where typing would add to it
        if (state.entry == null) focusRequester.requestFocus()
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(state = rememberScrollState())
            .imePadding()
            .padding(all = MaterialTheme.spacers.medium),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
    ) {
        Column {
            Text(
                text = stringResource(
                    id = if (state.entry == null) {
                        R.string.habittrack_habit_detail_add_entry_sheet_title
                    } else {
                        R.string.habittrack_habit_detail_edit_entry_sheet_title
                    }
                ),
                modifier = Modifier.accessibilityHeading(),
                style = TextStyle.Title,
                maxLines = 2,
            )
            Text(text = state.date.formatLong(), style = TextStyle.BodySubtle)
        }
        TextField(
            value = state.text,
            onValueChange = onTextChanged,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            label = habit.amountLabel(),
            enabled = !state.isSaving,
            errorText = state.error?.asString(habit.type),
            keyboardOptions = KeyboardOptions(
                keyboardType = when (habit.type) {
                    HabitType.VOLUME, HabitType.DURATION -> KeyboardType.Number
                    HabitType.NUMBER -> KeyboardType.Decimal
                },
            ),
        )
        Button(
            onClick = onSave,
            text = stringResource(id = R.string.habittrack_habit_detail_save_entry_button_label),
            modifier = Modifier.fillMaxWidth(),
            isLoading = state.isSaving,
        )
    }
}

/** Names the unit that [com.buildkt.habittrack.domain.parseAmount] reads. */
@Composable
private fun Habit.amountLabel(): String = when (type) {
    HabitType.VOLUME -> stringResource(id = R.string.habittrack_habit_detail_amount_milliliters_label)
    HabitType.DURATION -> stringResource(id = R.string.habittrack_habit_detail_amount_minutes_label)
    HabitType.NUMBER -> unitLabel?.takeIf { it.isNotBlank() }
        ?.let { stringResource(id = R.string.habittrack_habit_detail_amount_unit_label, it) }
        ?: stringResource(id = R.string.habittrack_habit_detail_amount_number_label)
}

@Composable
private fun AppError.asString(type: HabitType): String = when (this) {
    AppError.ValidationError.AmountNotPositive -> stringResource(
        id = when (type) {
            HabitType.VOLUME, HabitType.DURATION -> R.string.habittrack_habit_detail_invalid_whole_amount_error_message
            HabitType.NUMBER -> R.string.habittrack_habit_detail_invalid_number_amount_error_message
        }
    )
    else -> asString()
}
