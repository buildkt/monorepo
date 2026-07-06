package com.buildkt.habit.feature.addhabit

import com.buildkt.habit.domain.PredefinedHabit
import com.buildkt.habit.domain.StreakGoal
sealed interface AddHabitIntent {
    data object BackClicked : AddHabitIntent
    data class PaneLaunched(val predefinedHabitId: String?) : AddHabitIntent

    sealed interface PredefinedHabitLoadedResult : AddHabitIntent {

        data class Success(val predefinedHabit: PredefinedHabit) : SaveHabitResult

        data class Failure(val message: String) : SaveHabitResult
    }
    data class NameChanged(val value: String) : AddHabitIntent
    data class DescriptionChanged(val value: String) : AddHabitIntent
    data class StreakGoalChanged(val streakGoal: StreakGoal) : AddHabitIntent
    data class ColorSelected(val colorHex: String) : AddHabitIntent
    data class AdvancedExpandedChanged(val expanded: Boolean) : AddHabitIntent

    data class StartedAtChanged(val millis: Long?) : AddHabitIntent

    data class IncrementStepChanged(val step: Int) : AddHabitIntent

    data class NameValidationError(val error: String?) : AddHabitIntent
    data object SaveHabit : AddHabitIntent

    sealed interface SaveHabitResult : AddHabitIntent {
        data object Success : SaveHabitResult
        data class Failure(val message: String) : SaveHabitResult
    }
}
