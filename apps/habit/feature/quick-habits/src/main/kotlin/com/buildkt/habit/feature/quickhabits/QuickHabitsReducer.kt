package com.buildkt.habit.feature.quickhabits

import com.buildkt.mvi.Reducer

val QuickHabitsReducer = Reducer { state: QuickHabitsUiState, intent: QuickHabitsIntent ->
    when (intent) {
        is QuickHabitsIntent.PaneLaunched -> state.copy(
            isLoading = true
        )
        is QuickHabitsIntent.LoadPredefinedHabitsResult.Success -> state.copy(
            isLoading = false,
            habits = intent.habits,
            error = null
        )
        is QuickHabitsIntent.LoadPredefinedHabitsResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message
        )
        is QuickHabitsIntent.SearchClicked -> state.copy(isSearching = true)
        is QuickHabitsIntent.SearchQueryChanged -> state.copy(query = intent.query)
        is QuickHabitsIntent.SearchExpandedChanged -> state.copy(isSearching = false)
        else -> state
    }
}
