package com.buildkt.feature.habit.presentation.habitlist

import com.buildkt.feature.habit.domain.HabitRepository
import com.buildkt.mvi.sideEffect
import kotlinx.coroutines.delay

fun loadHabits(repository: HabitRepository) =
    sideEffect<HabitListUiState, HabitListIntent> { state, _ ->
        try {
            delay(600)
            val categories = repository.getCategories()
            val filterCategories = listOf("health", "nutrition", "mindfulness")
            val categoryList = categories
                .filter { it.id in filterCategories }
                .map { HabitListCategory(it.id, it.name.uppercase(), it.iconName) }
            val habits = repository.getUserHabits(state.selectedCategoryId).map { habit ->
                HabitWithCompletions(habit, repository.getCompletions(habit.id))
            }
            val setupProgress = repository.getSetupProgress()
            val currentEpochDay = System.currentTimeMillis() / 86_400_000
            HabitListIntent.LoadHabitsResult.Success(
                habits = habits,
                categories = categoryList,
                setupProgress = if (setupProgress.dismissed) null else setupProgress,
                currentEpochDay = currentEpochDay,
            )
        } catch (e: Exception) {
            HabitListIntent.LoadHabitsResult.Failure(message = e.message.orEmpty())
        }
    }

fun toggleHabitCompletion(repository: HabitRepository) =
    sideEffect<HabitListUiState, HabitListIntent> { state, intent ->
        if (intent !is HabitListIntent.HabitCompletionToggled) return@sideEffect null
        try {
            repository.toggleCompletion(intent.habitId, intent.epochDay)
            val current = state.habits.find { it.habit.id == intent.habitId }?.completedEpochDays ?: emptySet()
            val updated = if (intent.epochDay in current) current - intent.epochDay else current + intent.epochDay
            HabitListIntent.CompletionsUpdated(intent.habitId, updated)
        } catch (_: Exception) {
            null
        }
    }

fun dismissSetup(repository: HabitRepository) =
    sideEffect<HabitListUiState, HabitListIntent> { _, _ ->
        try {
            repository.dismissSetup()
        } catch (_: Exception) { }
        null
    }
