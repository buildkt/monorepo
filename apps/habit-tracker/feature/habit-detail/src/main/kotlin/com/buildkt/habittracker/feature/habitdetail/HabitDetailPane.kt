package com.buildkt.habittracker.feature.habitdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument

@MviScreen(
    uiState = HabitDetailUiState::class,
    intent = HabitDetailIntent::class,
)
@Composable
fun HabitDetailPane(
    state: HabitDetailUiState,
    onIntent: (HabitDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument habitId: String = "",
) {
    LaunchedEffect(habitId) { onIntent(HabitDetailIntent.LoadHabitDetail(habitId)) }

    ScreenScaffold(
        modifier = modifier,
        title = state.habit?.name ?: "Habit Detail",
        content = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(MaterialTheme.spacers.medium)
            ) {
                Text(text = "Statistics", style = TextStyle.Headline)
                Text(text = "Daily Average: ${state.average}")

                Text(text = "Graph goes here")
            }
        }
    )
}
