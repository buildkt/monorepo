package com.buildkt.habit.feature.habitlist

import com.buildkt.habit.domain.SetupProgress
import com.buildkt.mvi.TriggersSideEffect

sealed interface HabitListIntent {
    @TriggersSideEffect
    data object PaneLaunched : HabitListIntent

    @TriggersSideEffect
    data class CategorySelected(val categoryId: String?) : HabitListIntent

    @TriggersSideEffect
    data object SetupDismissed : HabitListIntent

    @TriggersSideEffect
    data class DateSelected(val epochDay: Long) : HabitListIntent

    @TriggersSideEffect
    data class HabitCompletionToggled(val habitId: String, val epochDay: Long) : HabitListIntent

    @TriggersSideEffect
    data object AddHabitClicked : HabitListIntent

    @TriggersSideEffect
    data object AnalyticsTabClicked : HabitListIntent

    @TriggersSideEffect
    data object SettingsTabClicked : HabitListIntent

    sealed interface LoadHabitsResult : HabitListIntent {
        data class Success(
            val habits: List<HabitWithCompletions>,
            val categories: List<HabitListCategory>,
            val setupProgress: SetupProgress?,
            val currentEpochDay: Long,
        ) : LoadHabitsResult

        data class Failure(val message: String) : LoadHabitsResult
    }

    data class CompletionsUpdated(val habitId: String, val completedEpochDays: Set<Long>) : HabitListIntent
}
