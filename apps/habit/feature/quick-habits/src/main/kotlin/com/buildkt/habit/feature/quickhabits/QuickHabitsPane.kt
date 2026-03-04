package com.buildkt.habit.feature.quickhabits

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Inbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.habit.domain.PredefinedHabit
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.bootstrap.components.ListItem
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.SurfaceTopAppBar
import com.buildkt.material3.components.SurfaceTopAppBarSearch
import com.buildkt.material3.components.SurfaceTopAppBarTitle
import com.buildkt.material3.components.Text
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private const val SEARCH_DEBOUNCE_MS = 300L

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
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = Unit) { onIntent(QuickHabitsIntent.PaneLaunched) }
    BackHandler(enabled = state.isSearching) {
        onIntent(QuickHabitsIntent.SearchQueryChanged(query = ""))
        onIntent(QuickHabitsIntent.SearchExpandedChanged)
    }
    // Debounce search: trigger side effect after user stops typing (or immediately when search opens with empty query).
    LaunchedEffect(state.query, state.isSearching) {
        if (!state.isSearching) return@LaunchedEffect
        if (state.query.isEmpty()) {
            onIntent(QuickHabitsIntent.TriggerSearch)
        } else {
            delay(SEARCH_DEBOUNCE_MS)
            onIntent(QuickHabitsIntent.TriggerSearch)
        }
    }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        topbar = {
            SurfaceTopAppBar(
                onBackClicked = { onIntent(QuickHabitsIntent.BackClicked) },
                title = {
                    if (state.isSearching) {
                        SurfaceTopAppBarSearch(
                            query = state.query,
                            onQueryChange = { onIntent(QuickHabitsIntent.SearchQueryChanged(query = it)) },
                            placeholder = "Search..."
                        )
                    } else {
                        SurfaceTopAppBarTitle(title = "Quick Habit")
                    }
                },
                actions = {
                    if (!state.isSearching) {
                        IconButton(onClick = { onIntent(QuickHabitsIntent.SearchClicked) }) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onIntent(QuickHabitsIntent.CreateCustomHabit) },
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Custom habit",
                )
                androidx.compose.material3.Text(text = "Custom")
            }
        },
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    ) {
        when {
            state.isLoading -> LoadingIndicator(supportingText = "Loading...")

            state.habits.isEmpty() -> EmptyState(
                title = "No habits found",
                description = "Try a different filter or search, or create a custom habit.",
                icon = Icons.Outlined.Inbox,
            )

            else -> {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                    verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
                ) {
                    if (!state.isSearching) {
                        item {
                            Text(
                                text = "Choose a predefined habit or create a custom one to get started.",
                                maxLines = 2,
                            )
                        }
                    }

                    itemsIndexed(items = state.habits, key = { _, habit -> habit.id }) { index, habit ->
                        ListItem(
                            onClick = { onIntent(QuickHabitsIntent.PredefinedHabitSelected(habit)) },
                            firstLine = habit.name,
                            secondLine = habit.description,
                        )
                        if (index < state.habits.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(top = MaterialTheme.spacers.extraSmall))
                        }
                    }
                }
            }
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
                    PredefinedHabit("1", "Meditate", "Meditate to clear your mind"),
                    PredefinedHabit("2", "Drink Water", "Stay hydrated"),
                ),
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

@Preview(name = "Quick Habits - Filtering")
@Composable
private fun QuickHabitsPaneFilteringPreview() {
    ExtendedMaterialTheme {
        QuickHabitsPane(
            state = QuickHabitsUiState(
                query = "Meditate",
                isLoading = false,
                habits = listOf(
                    PredefinedHabit("1", "Meditate", "Meditate to clear your mind"),
                ),
                isSearching = true,
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

@Preview(name = "Quick Habits - Loading")
@Composable
private fun QuickHabitsPaneLoadingPreview() {
    ExtendedMaterialTheme {
        QuickHabitsPane(
            state = QuickHabitsUiState(
                isLoading = true,
                habits = emptyList(),
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}


@Preview(name = "Quick Habits - Empty Lit")
@Composable
private fun QuickHabitsPaneEmptyListPreview() {
    ExtendedMaterialTheme {
        QuickHabitsPane(
            state = QuickHabitsUiState(
                isLoading = false,
                habits = emptyList(),
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
