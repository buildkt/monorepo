package com.buildkt.feature.habit.presentation.quickhabits

import androidx.compose.runtime.Immutable
import com.buildkt.feature.habit.domain.HabitType
import com.buildkt.feature.habit.domain.PredefinedHabit

@Immutable
data class QuickHabitsUiState(
    val isLoading: Boolean = true,
    val habits: List<PredefinedHabit> = emptyList(),
    val selectedHabitType: HabitType? = null,
    val searchQuery: String = "",
    val error: String? = null,
)
