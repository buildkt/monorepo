package com.buildkt.habittrack.feature.habitform

import com.buildkt.habittrack.domain.AppError.ValidationError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.MAX_AMOUNT_LENGTH
import com.buildkt.habittrack.domain.editableAmount
import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

private const val MAX_NAME_LENGTH = 40
private const val MAX_UNIT_LENGTH = 20

@MviReducer
val HabitFormReducer: Reducer<HabitFormUiState, HabitFormIntent> = Reducer { state, intent ->
    when (intent) {
        is HabitFormIntent.Load -> state.copy(isLoaded = state.isLoaded || intent.habitId == null, loadError = null)

        is HabitFormIntent.LoadResult.Success -> state.filledWith(intent.habit, isTypeLocked = intent.hasEntries)

        is HabitFormIntent.LoadResult.Failure -> state.copy(loadError = intent.error)

        is HabitFormIntent.NameChanged -> state.copy(
            name = intent.text.take(MAX_NAME_LENGTH),
            errors = state.errors - ValidationError.EmptyName,
        )

        // The amounts may be right in one unit and wrong in the other
        is HabitFormIntent.TypeSelected -> if (state.isTypeLocked) {
            state
        } else {
            state.copy(
                type = intent.type,
                errors = state.errors - ValidationError.GoalNotPositive - ValidationError.AmountNotPositive,
            )
        }

        is HabitFormIntent.UnitLabelChanged -> state.copy(unitLabel = intent.text.take(MAX_UNIT_LENGTH))

        is HabitFormIntent.GoalChanged -> state.copy(
            goal = intent.text.take(MAX_AMOUNT_LENGTH),
            errors = state.errors - ValidationError.GoalNotPositive,
        )

        is HabitFormIntent.QuickAddAmountChanged -> state.copy(
            quickAddAmounts = state.quickAddAmounts.mapIndexed { index, text ->
                if (index == intent.index) intent.text.take(MAX_AMOUNT_LENGTH) else text
            },
            errors = state.errors - ValidationError.AmountNotPositive,
        )

        is HabitFormIntent.Save -> state.copy(errors = emptySet(), saveError = null, isSaving = true)

        // Still saving, so nothing can be tapped while the screen closes
        is HabitFormIntent.SaveResult.Success -> state

        is HabitFormIntent.SaveResult.Invalid -> state.copy(errors = intent.errors, isSaving = false)

        is HabitFormIntent.SaveResult.Failure -> when (intent.error) {
            // Something was logged since the form opened
            ValidationError.TypeLocked -> state.copy(
                type = state.habit?.type ?: state.type,
                isTypeLocked = true,
                saveError = intent.error,
                isSaving = false,
            )
            else -> state.copy(saveError = intent.error, isSaving = false)
        }

        is HabitFormIntent.SaveErrorDismissed -> state.copy(saveError = null)

        is HabitFormIntent.NavigateBack -> state
    }
}

private fun HabitFormUiState.filledWith(habit: Habit, isTypeLocked: Boolean) = copy(
    isLoaded = true,
    habit = habit,
    isTypeLocked = isTypeLocked,
    name = habit.name,
    type = habit.type,
    unitLabel = habit.unitLabel.orEmpty(),
    goal = editableAmount(habit.dailyGoal, habit.type),
    quickAddAmounts = habit.quickAddTexts(),
)

private fun Habit.quickAddTexts(): List<String> {
    val texts = quickAddAmounts.map { editableAmount(it, type) }
    return texts + List((QUICK_ADD_COUNT - texts.size).coerceAtLeast(0)) { "" }
}

/** Only numbers count something the user names. */
internal val HabitType.hasUnitLabel: Boolean get() = this == HabitType.NUMBER
