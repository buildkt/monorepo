package com.buildkt.habittracker.feature.habitdetail

import com.buildkt.mvi.Reducer

val HabitDetailReducer: Reducer<HabitDetailUiState, HabitDetailIntent> = Reducer { state, intent ->
    when (intent) {
        is HabitDetailIntent.LoadHabitDetail -> state.copy(isLoading = true)
        is HabitDetailIntent.HabitDetailLoaded -> state.copy(
            isLoading = false,
            habit = intent.habit,
            dailyTotals = intent.dailyTotals,
            average = intent.average
        )
    }
}
