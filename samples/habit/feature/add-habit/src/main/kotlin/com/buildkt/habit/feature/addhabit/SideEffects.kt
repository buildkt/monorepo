package com.buildkt.habit.feature.addhabit

import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.repository.HabitRepository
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

fun loadCategories(repository: HabitRepository) =
    sideEffect<AddHabitUiState, AddHabitIntent> { _, _ ->
        val categories = repository.getCategories()
        AddHabitIntent.CategoriesLoaded(categories = categories)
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
                categoryIds = state.selectedCategoryIds.toList(),
                reminders = state.reminders,
                startedAtMillis = state.startedAtMillis,
                reminderMessage = state.reminderMessage.ifBlank { null },
                incrementStep = state.incrementStep,
            )
            repository.createHabit(habit)
            AddHabitIntent.SaveHabitResult.Success
        } catch (_: Exception) {
            AddHabitIntent.SaveHabitResult.Failure("Something went wrong. Please try again.")
        }
    }
