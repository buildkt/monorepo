package com.buildkt.habittracker.feature.habits

import androidx.compose.runtime.Immutable
import com.buildkt.habittracker.domain.Habit
import com.buildkt.habittracker.domain.AppError

@Immutable
data class HabitListUiState(
    val habits: List<Habit> = emptyList(),
    val isLoading: Boolean = false,
    val error: AppError? = null
)
