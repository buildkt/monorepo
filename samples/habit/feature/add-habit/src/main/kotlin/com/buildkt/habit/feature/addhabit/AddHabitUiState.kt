package com.buildkt.habit.feature.addhabit

import androidx.compose.runtime.Immutable
import com.buildkt.habit.domain.StreakFrequency
import com.buildkt.habit.domain.StreakGoal

@Immutable
data class AddHabitUiState(
    val name: String = "",
    val description: String = "",
    val colorHex: String = "#F44336",
    val streakGoal: StreakGoal = StreakGoal(
        frequency = StreakFrequency.DAILY,
        completionsPerDay = 1,
    ),
    val nameError: String? = null,
    val incrementStep: Int = 1,
    val isLoading: Boolean = false,
    val saveErrorMessage: String? = null,
) {
    val isFormValid: Boolean
        get() = name.isNotBlank() && nameError == null
}
