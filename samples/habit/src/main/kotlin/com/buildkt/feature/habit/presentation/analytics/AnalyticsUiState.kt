package com.buildkt.feature.habit.presentation.analytics

import androidx.compose.runtime.Immutable
import com.buildkt.feature.habit.domain.Habit
import com.buildkt.feature.habit.domain.HabitAnalytics

@Immutable
data class AnalyticsUiState(
    val isLoading: Boolean = true,
    val analytics: HabitAnalytics? = null,
    val habits: List<Habit> = emptyList(),
    val selectedHabitId: String? = null,
    val error: String? = null,
)
