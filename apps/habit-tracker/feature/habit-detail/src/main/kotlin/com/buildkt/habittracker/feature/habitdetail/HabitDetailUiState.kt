package com.buildkt.habittracker.feature.habitdetail

import androidx.compose.runtime.Immutable
import com.buildkt.habittracker.domain.Habit
import kotlinx.datetime.LocalDate

@Immutable
data class HabitDetailUiState(
    val habit: Habit? = null,
    val dailyTotals: List<Pair<LocalDate, Float>> = emptyList(),
    val average: Float = 0f,
    val isLoading: Boolean = false
)
