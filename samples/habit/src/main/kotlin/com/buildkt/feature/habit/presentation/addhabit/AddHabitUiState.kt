package com.buildkt.feature.habit.presentation.addhabit

import androidx.compose.runtime.Immutable
import com.buildkt.feature.habit.domain.Category
import com.buildkt.feature.habit.domain.Reminder
import com.buildkt.feature.habit.domain.StreakGoal

@Immutable
data class AddHabitUiState(
    val name: String = "",
    val nameError: String? = null,
    val description: String = "",
    val streakGoal: StreakGoal = StreakGoal(
        habitType = com.buildkt.feature.habit.domain.HabitType.POSITIVE,
        frequency = com.buildkt.feature.habit.domain.StreakFrequency.DAILY,
        completionsPerDay = 1,
    ),
    val colorHex: String = "#4FC3F7",
    val selectedCategoryIds: Set<String> = emptySet(),
    val availableCategories: List<Category> = emptyList(),
    val reminders: List<Reminder> = emptyList(),
    val advancedExpanded: Boolean = false,
    val startedAtMillis: Long? = null,
    val reminderMessage: String = "",
    val incrementStep: Int = 1,
    val isLoading: Boolean = false,
    val saveErrorMessage: String? = null,
) {
    val isFormValid: Boolean
        get() = name.isNotBlank() && nameError == null
}
