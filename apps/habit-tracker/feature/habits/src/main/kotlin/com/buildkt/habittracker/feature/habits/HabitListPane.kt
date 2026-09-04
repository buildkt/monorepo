package com.buildkt.habittracker.feature.habits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.buildkt.material3.components.FloatingActionButton
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@MviScreen(
    uiState = HabitListUiState::class,
    intent = HabitListIntent::class,
)
@Composable
fun HabitListPane(
    state: HabitListUiState,
    onIntent: (HabitListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(HabitListIntent.LoadHabits) }

    ScreenScaffold(
        modifier = modifier,
        title = "My Habits",
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(HabitListIntent.AddHabit) }) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Add Habit")
            }
        },
        content = {
            LazyColumn(
                contentPadding = PaddingValues(MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)
            ) {
                items(state.habits) { habit ->
                    Text(text = habit.name)
                }
            }
        }
    )
}
