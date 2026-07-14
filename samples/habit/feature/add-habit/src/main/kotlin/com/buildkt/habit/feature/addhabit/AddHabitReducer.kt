package com.buildkt.habit.feature.addhabit

import com.buildkt.mvi.Reducer

val AddHabitReducer: Reducer<AddHabitUiState, AddHabitIntent> = Reducer { state, intent ->
    when (intent) {
        is AddHabitIntent.PaneLaunched -> state.copy(
            isLoading = true,
        )

        is AddHabitIntent.PredefinedHabitLoadedResult.Success -> state.copy(
            isLoading = false,
            name = intent.predefinedHabit.name,
            description = intent.predefinedHabit.description
        )

        is AddHabitIntent.PredefinedHabitLoadedResult.Failure -> state.copy(
            isLoading = false,
        )

        is AddHabitIntent.NameChanged -> state.copy(
            name = intent.value
        )

        is AddHabitIntent.DescriptionChanged -> state.copy(
            description = intent.value
        )

        is AddHabitIntent.StreakGoalChanged -> state.copy(
            streakGoal = intent.streakGoal
        )

        is AddHabitIntent.ColorSelected -> state.copy(
            colorHex = intent.colorHex
        )

        is AddHabitIntent.IncrementStepChanged -> state.copy(
            incrementStep = intent.step.coerceAtLeast(minimumValue = 1)
        )

        is AddHabitIntent.NameValidationError -> state.copy(
            nameError = intent.error
        )

        is AddHabitIntent.SaveHabit -> state.copy(
            isLoading = true,
            saveErrorMessage = null
        )

        is AddHabitIntent.SaveHabitResult.Success -> state.copy(
            isLoading = false
        )

        is AddHabitIntent.SaveHabitResult.Failure -> state.copy(
            isLoading = false,
            saveErrorMessage = intent.message
        )

        else -> state
    }
}
