package com.buildkt.habittrack.feature.habitform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppError.ValidationError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.accessibility.accessibilityHeading
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.ColorPalettes
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument

@MviScreen(
    uiState = HabitFormUiState::class,
    intent = HabitFormIntent::class,
)
@Composable
fun HabitFormPane(
    state: HabitFormUiState,
    onIntent: (HabitFormIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument habitId: String? = null,
) {
    LaunchedEffect(habitId) { onIntent(HabitFormIntent.Load(habitId = habitId)) }

    val snackbarHostState = remember { SnackbarHostState() }
    val errorMessage = state.saveError?.asString()
    LaunchedEffect(errorMessage) {
        if (errorMessage != null) {
            snackbarHostState.showSnackbar(message = errorMessage)
            onIntent(HabitFormIntent.SaveErrorDismissed)
        }
    }

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(
            id = if (habitId == null) {
                R.string.habittrack_habit_form_add_screen_title
            } else {
                R.string.habittrack_habit_form_edit_screen_title
            }
        ),
        isLoading = !state.isLoaded && state.loadError == null,
        onBackClicked = { onIntent(HabitFormIntent.NavigateBack) },
        snackbarHostState = snackbarHostState,
    ) {
        if (state.loadError != null) {
            ErrorState(
                title = stringResource(id = R.string.habittrack_habit_form_error_state_title),
                description = state.loadError.asString(),
                onRetryClick = { onIntent(HabitFormIntent.Load(habitId = habitId)) },
                icon = Icons.Outlined.ErrorOutline,
            )
        } else if (state.isLoaded) {
            Fields(state = state, onIntent = onIntent)
        }
    }
}

@Composable
private fun Fields(state: HabitFormUiState, onIntent: (HabitFormIntent) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(state = rememberScrollState())
            .padding(all = MaterialTheme.spacers.medium),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
    ) {
        TextField(
            value = state.name,
            onValueChange = { onIntent(HabitFormIntent.NameChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = stringResource(id = R.string.habittrack_habit_form_name_field_label),
            enabled = !state.isSaving,
            errorText = stringResource(id = R.string.habittrack_habit_form_empty_name_error_message)
                .takeIf { ValidationError.EmptyName in state.errors },
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Next,
            ),
        )

        TypeSection(state = state, onSelected = { onIntent(HabitFormIntent.TypeSelected(it)) })

        if (state.type.hasUnitLabel) {
            TextField(
                value = state.unitLabel,
                onValueChange = { onIntent(HabitFormIntent.UnitLabelChanged(it)) },
                modifier = Modifier.fillMaxWidth(),
                label = stringResource(id = R.string.habittrack_habit_form_unit_field_label),
                enabled = !state.isSaving,
                supportingText = stringResource(id = R.string.habittrack_habit_form_unit_field_supporting_text),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
        }

        TextField(
            value = state.goal,
            onValueChange = { onIntent(HabitFormIntent.GoalChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = state.goalLabel(),
            enabled = !state.isSaving,
            errorText = state.type.invalidAmountText().takeIf { ValidationError.GoalNotPositive in state.errors },
            keyboardOptions = state.type.amountKeyboard(imeAction = ImeAction.Next),
        )

        QuickAddSection(
            state = state,
            onChanged = { index, text -> onIntent(HabitFormIntent.QuickAddAmountChanged(index = index, text = text)) },
        )

        Button(
            onClick = { onIntent(HabitFormIntent.Save) },
            text = stringResource(id = R.string.habittrack_habit_form_save_button_label),
            modifier = Modifier.fillMaxWidth(),
            isLoading = state.isSaving,
        )
    }
}

@Composable
private fun TypeSection(state: HabitFormUiState, onSelected: (HabitType) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small)) {
        SectionTitle(text = stringResource(id = R.string.habittrack_habit_form_type_section_title))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            FormTypes.forEachIndexed { index, type ->
                SegmentedButton(
                    selected = type == state.type,
                    onClick = { onSelected(type) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = FormTypes.size),
                    enabled = !state.isTypeLocked && !state.isSaving,
                    label = {
                        Text(
                            text = type.asString(),
                            style = TextStyle.Label,
                            color = LocalContentColor.current,
                        )
                    },
                )
            }
        }
        if (state.isTypeLocked) {
            Text(
                text = stringResource(id = R.string.habittrack_habit_form_type_locked_message),
                style = TextStyle.BodySubtle,
                maxLines = 3,
            )
        }
    }
}

@Composable
private fun QuickAddSection(state: HabitFormUiState, onChanged: (index: Int, text: String) -> Unit) {
    val isInvalid = ValidationError.AmountNotPositive in state.errors

    Column(verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small)) {
        SectionTitle(text = stringResource(id = R.string.habittrack_habit_form_quick_add_section_title))
        Text(
            text = stringResource(id = R.string.habittrack_habit_form_quick_add_section_description),
            style = TextStyle.BodySubtle,
            maxLines = 3,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small)) {
            state.quickAddAmounts.forEachIndexed { index, text ->
                val description = stringResource(
                    id = R.string.habittrack_habit_form_quick_add_field_content_description,
                    index + 1,
                )
                TextField(
                    value = text,
                    onValueChange = { onChanged(index, it) },
                    modifier = Modifier.weight(weight = 1f).semantics { contentDescription = description },
                    enabled = !state.isSaving,
                    keyboardOptions = state.type.amountKeyboard(
                        imeAction = if (index == state.quickAddAmounts.lastIndex) ImeAction.Done else ImeAction.Next,
                    ),
                )
            }
        }
        if (isInvalid) {
            // Below the three fields: it's too long for the width of one
            Text(
                text = state.type.invalidAmountText(),
                style = TextStyle.BodySubtle,
                maxLines = 3,
                color = MaterialTheme.colorScheme.error,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) =
    Text(text = text, modifier = Modifier.accessibilityHeading(), style = TextStyle.Title, maxLines = 2)

/** The most common first. */
private val FormTypes = listOf(HabitType.NUMBER, HabitType.DURATION, HabitType.VOLUME)

@Composable
private fun HabitType.asString(): String = stringResource(
    id = when (this) {
        HabitType.VOLUME -> R.string.habittrack_habit_form_volume_type_label
        HabitType.DURATION -> R.string.habittrack_habit_form_duration_type_label
        HabitType.NUMBER -> R.string.habittrack_habit_form_number_type_label
    }
)

/** Names the unit that [com.buildkt.habittrack.domain.parseAmount] reads. */
@Composable
private fun HabitFormUiState.goalLabel(): String = when (type) {
    HabitType.VOLUME -> stringResource(id = R.string.habittrack_habit_form_goal_milliliters_label)
    HabitType.DURATION -> stringResource(id = R.string.habittrack_habit_form_goal_minutes_label)
    HabitType.NUMBER -> unitLabel.trim().takeIf { it.isNotEmpty() }
        ?.let { stringResource(id = R.string.habittrack_habit_form_goal_unit_label, it) }
        ?: stringResource(id = R.string.habittrack_habit_form_goal_number_label)
}

@Composable
private fun HabitType.invalidAmountText(): String = stringResource(
    id = when (this) {
        HabitType.VOLUME, HabitType.DURATION -> R.string.habittrack_habit_form_invalid_whole_amount_error_message
        HabitType.NUMBER -> R.string.habittrack_habit_form_invalid_number_amount_error_message
    }
)

private fun HabitType.amountKeyboard(imeAction: ImeAction) = KeyboardOptions(
    keyboardType = when (this) {
        HabitType.VOLUME, HabitType.DURATION -> KeyboardType.Number
        HabitType.NUMBER -> KeyboardType.Decimal
    },
    imeAction = imeAction,
)

@Composable
private fun AppError.asString(): String = stringResource(
    id = when {
        this == ValidationError.TypeLocked -> R.string.habittrack_habit_form_type_locked_message
        this is AppError.Local && type == AppError.LocalType.DISK_FULL ->
            R.string.habittrack_habit_form_disk_full_error_message
        this is AppError.Local && type == AppError.LocalType.NOT_FOUND ->
            R.string.habittrack_habit_form_not_found_error_message
        else -> R.string.habittrack_habit_form_unknown_error_message
    }
)

@PreviewLightDark
@Composable
private fun HabitFormPanePreview_New() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        HabitFormPane(state = HabitFormUiState(isLoaded = true), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun HabitFormPanePreview_Invalid() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        HabitFormPane(
            state = HabitFormUiState(
                isLoaded = true,
                type = HabitType.DURATION,
                goal = "0",
                quickAddAmounts = listOf("5", "1.5", ""),
                errors = setOf(
                    ValidationError.EmptyName,
                    ValidationError.GoalNotPositive,
                    ValidationError.AmountNotPositive,
                ),
            ),
            onIntent = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun HabitFormPanePreview_Edit() {
    ExtendedMaterialTheme(palette = ColorPalettes.Ocean) {
        HabitFormPane(
            state = HabitFormUiState(
                isLoaded = true,
                habit = Habit(
                    id = "reading",
                    name = "Reading",
                    icon = HabitIcon.OTHER,
                    type = HabitType.NUMBER,
                    unitLabel = "pages",
                    dailyGoal = 2_000,
                    quickAddAmounts = listOf(500, 1_000),
                ),
                isTypeLocked = true,
                name = "Reading",
                unitLabel = "pages",
                goal = "20",
                quickAddAmounts = listOf("5", "10", ""),
            ),
            onIntent = {},
            habitId = "reading",
        )
    }
}
