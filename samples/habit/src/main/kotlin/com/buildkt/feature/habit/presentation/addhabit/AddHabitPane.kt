package com.buildkt.feature.habit.presentation.addhabit

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildkt.feature.habit.domain.Category
import com.buildkt.feature.habit.domain.HabitType
import com.buildkt.feature.habit.domain.StreakFrequency
import com.buildkt.feature.habit.domain.StreakGoal
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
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

private val PRESET_COLORS = listOf(
    "#F44336", "#E91E63", "#9C27B0", "#673AB7", "#3F51B5",
    "#2196F3", "#03A9F4", "#00BCD4", "#009688", "#4CAF50",
    "#8BC34A", "#CDDC39", "#FFEB3B", "#FFC107", "#FF9800",
    "#FF5722", "#795548", "#9E9E9E", "#607D8B", "#4FC3F7",
)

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
) {
    LaunchedEffect(Unit) { onIntent(AddHabitIntent.PaneLaunched) }
    val snackbarHostState = remember { SnackbarHostState() }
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
                Text(
                    text = "Streak goal: ${state.streakGoal.displaySummary()}",
                    style = TextStyle.BodySubtle,
                )
                Text(text = "Color:") // , style = TextStyle.TitleSmall
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.extraSmall),
                ) {
                    PRESET_COLORS.take(12).forEach { hex ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val selected = state.colorHex == hex
                        Column(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(color)
                                .then(
                                    if (selected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary)
                                    else Modifier
                                )
                                .clickable { onIntent(AddHabitIntent.ColorSelected(hex)) },
                        ) {}
                    }
                }
                Text(text = "Category:") // , style = TextStyle.TitleSmall
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                ) {
                    state.availableCategories.take(6).forEach { category ->
                        Button(
                            onClick = { onIntent(AddHabitIntent.CategoryToggled(category)) },
                            text = category.name,
                            style = ButtonStyle.Outlined,
                        )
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

@Preview(name = "Add Habit")
@Composable
private fun AddHabitPanePreview() {
    ExtendedMaterialTheme {
        AddHabitPane(
            state = AddHabitUiState(
                name = "Stretching",
                description = "Daily stretch",
                availableCategories = listOf(
                    Category("1", "Fitness", "dumbbell"),
                    Category("2", "Health", "heart"),
                ),
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
