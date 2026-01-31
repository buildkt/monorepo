package com.buildkt.feature.habit.presentation.quickhabits

import com.buildkt.mvi.Reducer

fun quickHabitsReducer(): Reducer<QuickHabitsUiState, QuickHabitsIntent> = Reducer { state, intent ->
    when (intent) {
        is QuickHabitsIntent.PaneLaunched -> state.copy(isLoading = true)
        is QuickHabitsIntent.LoadPredefinedHabitsResult.Success ->
            state.copy(isLoading = false, habits = intent.habits, error = null)
        is QuickHabitsIntent.LoadPredefinedHabitsResult.Failure ->
            state.copy(isLoading = false, error = intent.message)
        is QuickHabitsIntent.HabitTypeFilterChanged ->
            state.copy(selectedHabitType = intent.type)
        is QuickHabitsIntent.SearchQueryChanged ->
            state.copy(searchQuery = intent.query)
        else -> state
    }
}
