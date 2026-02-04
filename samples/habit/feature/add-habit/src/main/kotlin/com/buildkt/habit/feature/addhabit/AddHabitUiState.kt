package com.buildkt.habit.feature.addhabit

import androidx.compose.runtime.Immutable
import com.buildkt.habit.domain.Category
import com.buildkt.habit.domain.Reminder
import com.buildkt.habit.domain.HabitType
import com.buildkt.habit.domain.StreakFrequency
import com.buildkt.habit.domain.StreakGoal

@Immutable
data class AddHabitUiState(
    val name: String = "",
    val nameError: String? = null,
    val description: String = "",
    val streakGoal: StreakGoal = StreakGoal(
        habitType = HabitType.POSITIVE,
        frequency = StreakFrequency.DAILY,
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
