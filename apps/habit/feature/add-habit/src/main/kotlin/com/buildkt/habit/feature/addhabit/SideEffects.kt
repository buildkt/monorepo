package com.buildkt.habit.feature.addhabit

import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.repository.HabitRepository
import com.buildkt.habit.domain.repository.PredefinedHabitRepository
import com.buildkt.mvi.sideEffect

val addHabitValidateName =
    sideEffect<AddHabitUiState, AddHabitIntent> { state, _ ->
        val error = when {
            state.name.isBlank() -> "Name cannot be empty."
            state.name.length < 2 -> "Name must be at least 2 characters."
            else -> null
        }
        AddHabitIntent.NameValidationError(error = error)
    }

fun loadPredefinedHabit(repository: PredefinedHabitRepository) =
    sideEffect<AddHabitUiState, AddHabitIntent> { _, intent ->
        intent as AddHabitIntent.PaneLaunched

        val predefinedHabitId = intent
            .predefinedHabitId
            ?: return@sideEffect AddHabitIntent.PredefinedHabitLoadedResult.Failure(
                message = "No parent habit ID provided"
            )
        val predefinedHabit = repository.getHabit(id = predefinedHabitId)

        if (predefinedHabit ==
            null
        ) {
            AddHabitIntent.PredefinedHabitLoadedResult.Failure(message = "Invalid parent habit ID.")
        } else {
            AddHabitIntent.PredefinedHabitLoadedResult.Success(predefinedHabit = predefinedHabit)
        }
    }

fun saveHabit(repository: HabitRepository) =
    sideEffect<AddHabitUiState, AddHabitIntent> { state, _ ->
        try {
            val habit = Habit(
                id = "",
                name = state.name,
                description = state.description,
                streakGoal = state.streakGoal,
                colorHex = state.colorHex,
                categoryIds = listOf("health"),
                reminders = emptyList(),
                startedAtMillis = null,
                reminderMessage = null,
                incrementStep = 1,
            )
            repository.createHabit(habit)
            AddHabitIntent.SaveHabitResult.Success
        } catch (_: Exception) {
            AddHabitIntent.SaveHabitResult.Failure("Something went wrong. Please try again.")
        }
    }
