package com.buildkt.habittracker.feature.habits

import com.buildkt.mvi.Reducer

val HabitListReducer: Reducer<HabitListUiState, HabitListIntent> = Reducer { state, intent ->
    when (intent) {
        is HabitListIntent.LoadHabits -> state.copy(isLoading = true)
        is HabitListIntent.HabitsLoaded -> state.copy(isLoading = false, habits = intent.habits)
        else -> state
    }
}
