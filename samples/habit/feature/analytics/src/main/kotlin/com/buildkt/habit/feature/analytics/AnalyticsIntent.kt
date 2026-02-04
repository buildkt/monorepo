package com.buildkt.habit.feature.analytics

import com.buildkt.habit.domain.HabitAnalytics
import com.buildkt.habit.domain.Habit
import com.buildkt.mvi.TriggersSideEffect

sealed interface AnalyticsIntent {
    @TriggersSideEffect
    data object PaneLaunched : AnalyticsIntent

    @TriggersSideEffect
    data class HabitSelected(val habitId: String?) : AnalyticsIntent

    @TriggersSideEffect
    data object HabitsTabClicked : AnalyticsIntent

    @TriggersSideEffect
    data object SettingsTabClicked : AnalyticsIntent

    sealed interface LoadAnalyticsResult : AnalyticsIntent {
        data class Success(
            val analytics: HabitAnalytics,
            val habits: List<Habit>,
        ) : LoadAnalyticsResult

        data class Failure(val message: String) : LoadAnalyticsResult
    }
}
