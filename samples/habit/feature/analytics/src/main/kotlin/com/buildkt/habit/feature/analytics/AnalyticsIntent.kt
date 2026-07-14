package com.buildkt.habit.feature.analytics

import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.HabitAnalytics
sealed interface AnalyticsIntent {
    data object PaneLaunched : AnalyticsIntent
    data class HabitSelected(val habitId: String?) : AnalyticsIntent
    data object HabitsTabClicked : AnalyticsIntent
    data object SettingsTabClicked : AnalyticsIntent

    sealed interface LoadAnalyticsResult : AnalyticsIntent {
        data class Success(val analytics: HabitAnalytics, val habits: List<Habit>,) : LoadAnalyticsResult

        data class Failure(val message: String) : LoadAnalyticsResult
    }
}
