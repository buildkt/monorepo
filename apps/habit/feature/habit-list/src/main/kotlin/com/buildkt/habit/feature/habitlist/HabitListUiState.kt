package com.buildkt.habit.feature.habitlist

import androidx.compose.runtime.Immutable
import com.buildkt.habit.domain.Habit

@Immutable
data class HabitWithCompletions(
    val habit: Habit,
    val completedEpochDays: Set<Long>,
)

@Immutable
data class HabitListUiState(
    val isLoading: Boolean = true,
    val habits: List<HabitWithCompletions> = emptyList(),
    val categories: List<HabitListCategory> = emptyList(),
    val selectedCategoryId: String? = "health",
    val selectedEpochDay: Long = 0L,
    val error: String? = null,
)

@Immutable
data class HabitListCategory(
    val id: String,
    val name: String,
    val iconName: String,
)
