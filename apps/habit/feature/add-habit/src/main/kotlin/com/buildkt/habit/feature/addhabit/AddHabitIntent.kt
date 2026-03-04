package com.buildkt.habit.feature.addhabit

import com.buildkt.habit.domain.PredefinedHabit
import com.buildkt.habit.domain.StreakGoal
import com.buildkt.mvi.TriggersSideEffect

sealed interface AddHabitIntent {
    @TriggersSideEffect
    data object BackClicked : AddHabitIntent

    @TriggersSideEffect
    data class PaneLaunched(val predefinedHabitId: String?) : AddHabitIntent

    sealed interface PredefinedHabitLoadedResult : AddHabitIntent {

        data class Success(val predefinedHabit: PredefinedHabit) : SaveHabitResult

        data class Failure(val message: String) : SaveHabitResult
    }

    @TriggersSideEffect
    data class NameChanged(val value: String) : AddHabitIntent

    @TriggersSideEffect
    data class DescriptionChanged(val value: String) : AddHabitIntent

    @TriggersSideEffect
    data class StreakGoalChanged(val streakGoal: StreakGoal) : AddHabitIntent

    @TriggersSideEffect
    data class ColorSelected(val colorHex: String) : AddHabitIntent

    @TriggersSideEffect
    data class AdvancedExpandedChanged(val expanded: Boolean) : AddHabitIntent

    data class StartedAtChanged(val millis: Long?) : AddHabitIntent

    data class IncrementStepChanged(val step: Int) : AddHabitIntent

    data class NameValidationError(val error: String?) : AddHabitIntent

    @TriggersSideEffect
    data object SaveHabit : AddHabitIntent

    sealed interface SaveHabitResult : AddHabitIntent {
        @TriggersSideEffect
        data object Success : SaveHabitResult

        @TriggersSideEffect
        data class Failure(val message: String) : SaveHabitResult
    }
}
