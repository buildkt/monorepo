package com.buildkt.feature.habit.presentation.quickhabits

import com.buildkt.feature.habit.domain.HabitType
import com.buildkt.feature.habit.domain.PredefinedHabit
import com.buildkt.mvi.TriggersSideEffect

sealed interface QuickHabitsIntent {
    @TriggersSideEffect
    data object BackClicked : QuickHabitsIntent

    @TriggersSideEffect
    data object PaneLaunched : QuickHabitsIntent

    @TriggersSideEffect
    data class HabitTypeFilterChanged(val type: HabitType?) : QuickHabitsIntent

    @TriggersSideEffect
    data class SearchQueryChanged(val query: String) : QuickHabitsIntent

    @TriggersSideEffect
    data class PredefinedHabitSelected(val habit: PredefinedHabit) : QuickHabitsIntent

    @TriggersSideEffect
    data object CreateCustomHabit : QuickHabitsIntent

    sealed interface LoadPredefinedHabitsResult : QuickHabitsIntent {
        data class Success(val habits: List<PredefinedHabit>) : LoadPredefinedHabitsResult
        data class Failure(val message: String) : LoadPredefinedHabitsResult
    }
}
