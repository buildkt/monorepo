package com.buildkt.feature.habit.presentation.analytics

import com.buildkt.mvi.Reducer

fun analyticsReducer(): Reducer<AnalyticsUiState, AnalyticsIntent> = Reducer { state, intent ->
    when (intent) {
        is AnalyticsIntent.PaneLaunched -> state.copy(isLoading = true)
        is AnalyticsIntent.LoadAnalyticsResult.Success -> state.copy(
            isLoading = false,
            analytics = intent.analytics,
            habits = intent.habits,
            error = null,
        )
        is AnalyticsIntent.LoadAnalyticsResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )
        is AnalyticsIntent.HabitSelected -> state.copy(selectedHabitId = intent.habitId)
        is AnalyticsIntent.HabitsTabClicked,
        is AnalyticsIntent.SettingsTabClicked -> state
    }
}
