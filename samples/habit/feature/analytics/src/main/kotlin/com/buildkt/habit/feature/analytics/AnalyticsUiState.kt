package com.buildkt.habit.feature.analytics

import androidx.compose.runtime.Immutable
import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.HabitAnalytics

@Immutable
data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val analytics: HabitAnalytics? = null,
    val habits: List<Habit> = emptyList(),
    val selectedHabitId: String? = null,
    val error: String? = null,
)
