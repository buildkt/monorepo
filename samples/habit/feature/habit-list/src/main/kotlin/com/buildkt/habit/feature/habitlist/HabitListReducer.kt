package com.buildkt.habit.feature.habitlist

import com.buildkt.mvi.Reducer

val HabitListReducer: Reducer<HabitListUiState, HabitListIntent> = Reducer { state, intent ->
    when (intent) {
        is HabitListIntent.PaneLaunched -> state.copy(isLoading = true)
        is HabitListIntent.LoadHabitsResult.Success -> state.copy(
            isLoading = false,
            habits = intent.habits,
            selectedEpochDay = intent.currentEpochDay,
            error = null,
        )
        is HabitListIntent.LoadHabitsResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )
        is HabitListIntent.CategorySelected -> state.copy(selectedCategoryId = intent.categoryId)
        is HabitListIntent.DateSelected -> state.copy(selectedEpochDay = intent.epochDay)
        is HabitListIntent.CompletionsUpdated -> {
            val updated = state.habits.map { item ->
                if (item.habit.id == intent.habitId) {
                    item.copy(completedEpochDays = intent.completedEpochDays)
                } else {
                    item
                }
            }
            state.copy(habits = updated)
        }
        is HabitListIntent.HabitCompletionToggled,
        is HabitListIntent.AddHabitClicked,
        is HabitListIntent.AnalyticsTabClicked,
        is HabitListIntent.SettingsTabClicked -> state
    }
}
