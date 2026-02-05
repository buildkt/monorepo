package com.buildkt.habit.feature.addhabit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.habit.domain.StreakFrequency
import com.buildkt.habit.domain.StreakGoal
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import androidx.core.graphics.toColorInt
import com.buildkt.mvi.NavArgument

@MviScreen(
    uiState = AddHabitUiState::class,
    intent = AddHabitIntent::class
)
@Composable
fun AddHabitPane(
    state: AddHabitUiState,
    onIntent: (AddHabitIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
    @NavArgument predefinedHabitId: String? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val colorSelectorScrollState = rememberScrollState()

    LaunchedEffect(key1 = Unit) { onIntent(AddHabitIntent.PaneLaunched(predefinedHabitId)) }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "Add Habit",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(AddHabitIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        bottomBar = {
            Button(
                onClick = { onIntent(AddHabitIntent.SaveHabit) },
                enabled = state.isFormValid,
                text = "Add Habit",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacers.medium),
            )
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacers.medium)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium),
            ) {
                TextField(
                    value = state.name,
                    onValueChange = { onIntent(AddHabitIntent.NameChanged(it)) },
                    label = "Name",
                    supportingText = "e.g., Stretching",
                    errorText = state.nameError,
                    leadingIcon = { Icon(Icons.Outlined.FitnessCenter, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                )
                TextField(
                    value = state.description,
                    onValueChange = { onIntent(AddHabitIntent.DescriptionChanged(it)) },
                    label = "Description",
                    supportingText = "Optional",
                    modifier = Modifier.fillMaxWidth(),
                )
                StreakGoalExpandableInput(
                    streakGoal = state.streakGoal,
                    onStreakGoalChanged = { onIntent(AddHabitIntent.StreakGoalChanged(it)) },
                )
                Text(
                    text = "Color"
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.extraSmall),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(state = colorSelectorScrollState),
                ) {
                    PRESET_COLORS.forEach { hex ->
                        val color = Color(color = hex.toColorInt())
                        val selected = state.colorHex == hex

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(size = MaterialTheme.spacers.extraLarge)
                                .clip(shape = MaterialTheme.shapes.small)
                                .background(color)
                                .clickable { onIntent(AddHabitIntent.ColorSelected(colorHex = hex)) },
                        ) {
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }

                if (state.saveErrorMessage != null) {
                    Text(
                        text = state.saveErrorMessage,
                        style = TextStyle.BodySubtle,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
    )
}

@Composable
private fun StreakGoalExpandableInput(
    streakGoal: StreakGoal,
    onStreakGoalChanged: (StreakGoal) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val rotationAngle by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "chevron_rotation",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { expanded = !expanded }
            .padding(MaterialTheme.spacers.medium),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "Streak goal",
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = streakGoal.displaySummary(),
                    style = TextStyle.Body,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.rotate(rotationAngle),
            )
        }

        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
            ) {
                Text(
                    text = "Frequency",
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                ) {
                    StreakFrequency.entries.forEach { frequency ->
                        FilterChip(
                            selected = streakGoal.frequency == frequency,
                            onClick = {
                                val newGoal = when (frequency) {
                                    StreakFrequency.DAILY -> streakGoal.copy(
                                        frequency = frequency,
                                        completionsPerDay = streakGoal.completionsPerDay.coerceAtLeast(1),
                                    )
                                    StreakFrequency.WEEKLY -> streakGoal.copy(
                                        frequency = frequency,
                                        timesPerWeek = streakGoal.timesPerWeek ?: 3,
                                    )
                                    StreakFrequency.MONTHLY -> streakGoal.copy(
                                        frequency = frequency,
                                        timesPerMonth = streakGoal.timesPerMonth ?: 10,
                                    )
                                }
                                onStreakGoalChanged(newGoal)
                            },
                            label = {
                                Text(
                                    text = frequency.name.lowercase().replaceFirstChar { it.uppercase() },
                                )
                            },
                        )
                    }
                }

                val (countLabel, countValue, onCountChange) = when (streakGoal.frequency) {
                    StreakFrequency.DAILY -> Triple(
                        "Times per day",
                        streakGoal.completionsPerDay.toString(),
                    ) { value: String ->
                        val count = value.toIntOrNull() ?: 1
                        onStreakGoalChanged(streakGoal.copy(completionsPerDay = count.coerceAtLeast(1)))
                    }
                    StreakFrequency.WEEKLY -> Triple(
                        "Times per week",
                        (streakGoal.timesPerWeek ?: 1).toString(),
                    ) { value: String ->
                        val count = value.toIntOrNull() ?: 1
                        onStreakGoalChanged(streakGoal.copy(timesPerWeek = count.coerceAtLeast(1)))
                    }
                    StreakFrequency.MONTHLY -> Triple(
                        "Times per month",
                        (streakGoal.timesPerMonth ?: 1).toString(),
                    ) { value: String ->
                        val count = value.toIntOrNull() ?: 1
                        onStreakGoalChanged(streakGoal.copy(timesPerMonth = count.coerceAtLeast(1)))
                    }
                }

                TextField(
                    value = countValue,
                    onValueChange = onCountChange,
                    label = countLabel,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun AddHabitPanePreview() {
    ExtendedMaterialTheme {
        AddHabitPane(
            state = AddHabitUiState(
                name = "Stretching",
                description = "Daily stretch",
                colorHex = "#F44336"
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

private val PRESET_COLORS = listOf(
    "#F44336", "#E91E63", "#9C27B0", "#673AB7", "#3F51B5",
    "#2196F3", "#03A9F4", "#00BCD4", "#009688", "#4CAF50",
    "#8BC34A", "#CDDC39", "#FFEB3B", "#FFC107", "#FF9800",
    "#FF5722", "#795548", "#9E9E9E", "#607D8B", "#4FC3F7",
)
