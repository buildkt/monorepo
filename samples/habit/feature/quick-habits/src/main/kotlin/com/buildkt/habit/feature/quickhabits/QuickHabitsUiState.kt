package com.buildkt.habit.feature.quickhabits

import androidx.compose.runtime.Immutable
import com.buildkt.habit.domain.HabitType
import com.buildkt.habit.domain.PredefinedHabit

@Immutable
data class QuickHabitsUiState(
    val isLoading: Boolean = true,
    val habits: List<PredefinedHabit> = emptyList(),
    val selectedHabitType: HabitType? = null,
    val searchQuery: String = "",
    val error: String? = null,
)
