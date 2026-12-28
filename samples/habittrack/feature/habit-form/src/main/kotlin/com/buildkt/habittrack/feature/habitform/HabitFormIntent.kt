package com.buildkt.habittrack.feature.habitform

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitType

sealed interface HabitFormIntent {

    /** Opens the form for the habit, or for a new one when [habitId] is `null`. What was typed already stays. */
    data class Load(val habitId: String?) : HabitFormIntent

    sealed interface LoadResult : HabitFormIntent {
        data class Success(val habit: Habit, val hasEntries: Boolean) : LoadResult
        data class Failure(val error: AppError) : LoadResult
    }

    data class NameChanged(val text: String) : HabitFormIntent

    data class TypeSelected(val type: HabitType) : HabitFormIntent

    data class UnitLabelChanged(val text: String) : HabitFormIntent

    data class GoalChanged(val text: String) : HabitFormIntent

    /** @property index Which of the buttons, from 0. */
    data class QuickAddAmountChanged(val index: Int, val text: String) : HabitFormIntent

    data object Save : HabitFormIntent

    sealed interface SaveResult : HabitFormIntent {
        data object Success : SaveResult

        /** Nothing was saved: the fields break these rules. */
        data class Invalid(val errors: Set<AppError.ValidationError>) : SaveResult

        data class Failure(val error: AppError) : SaveResult
    }

    data object SaveErrorDismissed : HabitFormIntent

    data object NavigateBack : HabitFormIntent
}
