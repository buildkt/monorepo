package com.buildkt.feature.habit.presentation.addhabit

import com.buildkt.mvi.Reducer

fun addHabitReducer(): Reducer<AddHabitUiState, AddHabitIntent> = Reducer { state, intent ->
    when (intent) {
        is AddHabitIntent.NameChanged -> state.copy(name = intent.value)
        is AddHabitIntent.DescriptionChanged -> state.copy(description = intent.value)
        is AddHabitIntent.StreakGoalChanged -> state.copy(streakGoal = intent.streakGoal)
        is AddHabitIntent.ColorSelected -> state.copy(colorHex = intent.colorHex)
        is AddHabitIntent.CategoryToggled -> {
            val ids = state.selectedCategoryIds.toMutableSet()
            if (ids.contains(intent.category.id)) ids.remove(intent.category.id)
            else ids.add(intent.category.id)
            state.copy(selectedCategoryIds = ids)
        }
        is AddHabitIntent.ReminderAdded ->
            state.copy(reminders = state.reminders + intent.reminder)
        is AddHabitIntent.ReminderRemoved ->
            state.copy(reminders = state.reminders.filter { it.id != intent.reminder.id })
        is AddHabitIntent.AdvancedExpandedChanged -> state.copy(advancedExpanded = intent.expanded)
        is AddHabitIntent.StartedAtChanged -> state.copy(startedAtMillis = intent.millis)
        is AddHabitIntent.ReminderMessageChanged -> state.copy(reminderMessage = intent.value)
        is AddHabitIntent.IncrementStepChanged -> state.copy(incrementStep = intent.step.coerceAtLeast(1))
        is AddHabitIntent.NameValidationError -> state.copy(nameError = intent.error)
        is AddHabitIntent.PaneLaunched -> state
        is AddHabitIntent.CategoriesLoaded -> state.copy(availableCategories = intent.categories)
        is AddHabitIntent.SaveHabit -> state.copy(isLoading = true, saveErrorMessage = null)
        is AddHabitIntent.SaveHabitResult.Success -> state.copy(isLoading = false)
        is AddHabitIntent.SaveHabitResult.Failure ->
            state.copy(isLoading = false, saveErrorMessage = intent.message)
        else -> state
    }
}
