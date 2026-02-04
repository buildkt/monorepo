package com.buildkt.feature.habit.presentation.analytics

import com.buildkt.feature.habit.domain.HabitAnalytics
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
            val habits: List<com.buildkt.feature.habit.domain.Habit>,
        ) : LoadAnalyticsResult

        data class Failure(val message: String) : LoadAnalyticsResult
    }
}
