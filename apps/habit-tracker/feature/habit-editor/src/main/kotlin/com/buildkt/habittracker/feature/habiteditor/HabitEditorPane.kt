package com.buildkt.habittracker.feature.habiteditor

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument

@MviScreen(
    uiState = HabitEditorUiState::class,
    intent = HabitEditorIntent::class,
)
@Composable
fun HabitEditorPane(
    state: HabitEditorUiState,
    onIntent: (HabitEditorIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument habitId: String = "new",
) {
    ScreenScaffold(
        modifier = modifier,
        title = if (habitId == "new") "Add Habit" else "Edit Habit",
        content = {
            Text(text = "Habit Editor for $habitId")
        }
    )
}
