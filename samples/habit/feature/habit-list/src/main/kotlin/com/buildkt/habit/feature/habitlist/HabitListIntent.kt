package com.buildkt.habit.feature.habitlist

sealed interface HabitListIntent {
    data object PaneLaunched : HabitListIntent
    data class CategorySelected(val categoryId: String?) : HabitListIntent
    data class DateSelected(val epochDay: Long) : HabitListIntent
    data class HabitCompletionToggled(val habitId: String, val epochDay: Long) : HabitListIntent
    data object AddHabitClicked : HabitListIntent
    data object AnalyticsTabClicked : HabitListIntent
    data object SettingsTabClicked : HabitListIntent

    sealed interface LoadHabitsResult : HabitListIntent {
        data class Success(val habits: List<HabitWithCompletions>, val currentEpochDay: Long,) : LoadHabitsResult

        data class Failure(val message: String) : LoadHabitsResult
    }

    data class CompletionsUpdated(val habitId: String, val completedEpochDays: Set<Long>) : HabitListIntent
}
