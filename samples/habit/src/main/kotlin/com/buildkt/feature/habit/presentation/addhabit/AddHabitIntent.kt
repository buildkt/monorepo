package com.buildkt.feature.habit.presentation.addhabit

import com.buildkt.feature.habit.domain.Category
import com.buildkt.feature.habit.domain.Reminder
import com.buildkt.feature.habit.domain.StreakGoal
import com.buildkt.mvi.TriggersSideEffect

sealed interface AddHabitIntent {
    @TriggersSideEffect
    data object BackClicked : AddHabitIntent

    @TriggersSideEffect
    data object PaneLaunched : AddHabitIntent

    @TriggersSideEffect
    data class NameChanged(val value: String) : AddHabitIntent

    @TriggersSideEffect
    data class DescriptionChanged(val value: String) : AddHabitIntent

    @TriggersSideEffect
    data class StreakGoalChanged(val streakGoal: StreakGoal) : AddHabitIntent

    @TriggersSideEffect
    data class ColorSelected(val colorHex: String) : AddHabitIntent

    @TriggersSideEffect
    data class CategoryToggled(val category: Category) : AddHabitIntent

    @TriggersSideEffect
    data object AddReminderClicked : AddHabitIntent

    data class ReminderAdded(val reminder: Reminder) : AddHabitIntent

    data class ReminderRemoved(val reminder: Reminder) : AddHabitIntent

    @TriggersSideEffect
    data class AdvancedExpandedChanged(val expanded: Boolean) : AddHabitIntent

    data class StartedAtChanged(val millis: Long?) : AddHabitIntent

    @TriggersSideEffect
    data class ReminderMessageChanged(val value: String) : AddHabitIntent

    data class IncrementStepChanged(val step: Int) : AddHabitIntent

    data class NameValidationError(val error: String?) : AddHabitIntent

    @TriggersSideEffect
    data object SaveHabit : AddHabitIntent

    data class CategoriesLoaded(val categories: List<Category>) : AddHabitIntent

    sealed interface SaveHabitResult : AddHabitIntent {
        @TriggersSideEffect
        data object Success : SaveHabitResult

        @TriggersSideEffect
        data class Failure(val message: String) : SaveHabitResult
    }
}
