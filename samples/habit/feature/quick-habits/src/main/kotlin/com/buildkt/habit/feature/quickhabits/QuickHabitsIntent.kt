package com.buildkt.habit.feature.quickhabits

import com.buildkt.habit.domain.PredefinedHabit
import com.buildkt.mvi.TriggersSideEffect

sealed interface QuickHabitsIntent {
    @TriggersSideEffect
    data object BackClicked : QuickHabitsIntent

    @TriggersSideEffect
    data object PaneLaunched : QuickHabitsIntent

    data object SearchClicked : QuickHabitsIntent

    data object SearchExpandedChanged : QuickHabitsIntent

    /** Updates the search query in state only; actual search is triggered by [TriggerSearch] after debounce. */
    data class SearchQueryChanged(val query: String) : QuickHabitsIntent

    /** Triggers the predefined-habits search side effect (called after debounce from Pane). */
    @TriggersSideEffect
    data object TriggerSearch : QuickHabitsIntent

    @TriggersSideEffect
    data class PredefinedHabitSelected(val habit: PredefinedHabit) : QuickHabitsIntent

    @TriggersSideEffect
    data object CreateCustomHabit : QuickHabitsIntent

    sealed interface LoadPredefinedHabitsResult : QuickHabitsIntent {
        data class Success(val habits: List<PredefinedHabit>) : LoadPredefinedHabitsResult
        data class Failure(val message: String) : LoadPredefinedHabitsResult
    }
}
