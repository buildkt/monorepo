package com.buildkt.habittrack.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.material3.accessibility.accessibilityHeading
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers

/** The content of the *Other amount* sheet. */
@Composable
internal fun OtherAmountForm(
    state: OtherAmountUiState,
    onTextChanged: (String) -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(state = rememberScrollState())
            .imePadding()
            .padding(all = MaterialTheme.spacers.medium),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
    ) {
        Text(
            text = stringResource(id = R.string.habittrack_today_other_amount_sheet_title, state.habit.name),
            modifier = Modifier.accessibilityHeading(),
            style = TextStyle.Title,
            maxLines = 2,
        )
        TextField(
            value = state.text,
            onValueChange = onTextChanged,
            modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
            label = state.habit.amountLabel(),
            enabled = !state.isSaving,
            errorText = state.error?.asString(state.habit.type),
            keyboardOptions = KeyboardOptions(
                keyboardType = when (state.habit.type) {
                    HabitType.VOLUME, HabitType.DURATION -> KeyboardType.Number
                    HabitType.NUMBER -> KeyboardType.Decimal
                },
            ),
        )
        Button(
            onClick = onSave,
            text = stringResource(id = R.string.habittrack_today_other_amount_save_button_label),
            modifier = Modifier.fillMaxWidth(),
            isLoading = state.isSaving,
        )
    }
}

/** Names the unit that [com.buildkt.habittrack.domain.parseAmount] reads. */
@Composable
private fun Habit.amountLabel(): String = when (type) {
    HabitType.VOLUME -> stringResource(id = R.string.habittrack_today_other_amount_milliliters_label)
    HabitType.DURATION -> stringResource(id = R.string.habittrack_today_other_amount_minutes_label)
    HabitType.NUMBER -> unitLabel?.takeIf { it.isNotBlank() }
        ?.let { stringResource(id = R.string.habittrack_today_other_amount_unit_label, it) }
        ?: stringResource(id = R.string.habittrack_today_other_amount_number_label)
}

@Composable
private fun AppError.asString(type: HabitType): String = when (this) {
    AppError.ValidationError.AmountNotPositive -> when (type) {
        HabitType.VOLUME, HabitType.DURATION ->
            stringResource(id = R.string.habittrack_today_invalid_whole_amount_error_message)
        HabitType.NUMBER -> stringResource(id = R.string.habittrack_today_invalid_number_amount_error_message)
    }
    else -> asString()
}
