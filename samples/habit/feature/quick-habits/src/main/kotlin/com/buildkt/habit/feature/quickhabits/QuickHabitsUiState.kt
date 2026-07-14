package com.buildkt.habit.feature.quickhabits

import androidx.compose.runtime.Immutable
import com.buildkt.habit.domain.PredefinedHabit

@Immutable
data class QuickHabitsUiState(
    val habits: List<PredefinedHabit> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = true,
    val isSearching: Boolean = false,
    val error: String? = null,
)
