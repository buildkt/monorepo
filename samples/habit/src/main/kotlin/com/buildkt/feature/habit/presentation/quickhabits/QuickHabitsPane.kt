package com.buildkt.feature.habit.presentation.quickhabits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.feature.habit.domain.HabitType
import com.buildkt.feature.habit.domain.PredefinedHabit
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@MviScreen(
    uiState = QuickHabitsUiState::class,
    intent = QuickHabitsIntent::class
)
@Composable
fun QuickHabitsPane(
    state: QuickHabitsUiState,
    onIntent: (QuickHabitsIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(QuickHabitsIntent.PaneLaunched) }
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        title = "Quick Habits",
        onBackClicked = { onIntent(QuickHabitsIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = MaterialTheme.spacers.medium),
        ) {
            Text(
                text = "Choose predefined habits to get started",
                //style = TextStyle.BodySubtle,
                modifier = Modifier.padding(bottom = MaterialTheme.spacers.small),
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                modifier = Modifier.padding(bottom = MaterialTheme.spacers.small),
            ) {
                OutlinedButton(onClick = { onIntent(QuickHabitsIntent.HabitTypeFilterChanged(null)) }) {
                    Text("All")
                }
                OutlinedButton(onClick = { onIntent(QuickHabitsIntent.HabitTypeFilterChanged(HabitType.POSITIVE)) }) {
                    Text("Positive")
                }
                OutlinedButton(onClick = { onIntent(QuickHabitsIntent.HabitTypeFilterChanged(HabitType.NEGATIVE)) }) {
                    Text("Negative")
                }
            }
            TextField(
                value = state.searchQuery,
                onValueChange = { onIntent(QuickHabitsIntent.SearchQueryChanged(it)) },
                label = "Search",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = MaterialTheme.spacers.small),
            )
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Loading...") // , style = TextStyle.BodySubtle
                    }
                }
                state.habits.isEmpty() -> {
                    EmptyState(
                        title = "No habits found",
                        description = "Try a different filter or search, or create a custom habit.",
                        icon = Icons.Outlined.Inbox,
                    )
                }
                else -> {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        contentPadding = PaddingValues(vertical = MaterialTheme.spacers.medium),
                        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                    ) {
                        items(state.habits, key = { it.id }) { habit ->
                            HabitCard(
                                habit = habit,
                                onClick = { onIntent(QuickHabitsIntent.PredefinedHabitSelected(habit)) },
                            )
                        }
                    }
                }
            }
            Button(
                text = "Create custom habit",
                onClick = { onIntent(QuickHabitsIntent.CreateCustomHabit) },
                leadingIcon = Icons.Default.Add,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MaterialTheme.spacers.medium, bottom = MaterialTheme.spacers.large),
            )
        }
    }
}

@Composable
private fun HabitCard(
    habit: PredefinedHabit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.extraSmall),
        ) {
            Icon(
                imageVector = Icons.Outlined.FitnessCenter,
                contentDescription = null,
                modifier = Modifier.padding(bottom = MaterialTheme.spacers.extraSmall),
            )
            Text(
                text = habit.name,
                //style = TextStyle.TitleSmall,
            )
            Text(
                text = habit.description,
            //     style = TextStyle.BodySubtle,
                maxLines = 2,
            )
        }
    }
}

@Preview(name = "Quick Habits")
@Composable
private fun QuickHabitsPanePreview() {
    ExtendedMaterialTheme {
        QuickHabitsPane(
            state = QuickHabitsUiState(
                isLoading = false,
                habits = listOf(
                    PredefinedHabit("1", "MEDITATE", "Meditate to clear your mind", "lotus", HabitType.POSITIVE),
                    PredefinedHabit("2", "DRINK WATER", "Stay hydrated", "water", HabitType.POSITIVE),
                ),
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
