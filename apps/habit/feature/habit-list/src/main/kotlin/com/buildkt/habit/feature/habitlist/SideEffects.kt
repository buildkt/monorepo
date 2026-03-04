package com.buildkt.habit.feature.habitlist

import com.buildkt.habit.domain.repository.HabitRepository
import com.buildkt.mvi.sideEffect
import kotlinx.coroutines.delay

fun loadHabits(repository: HabitRepository) = sideEffect<HabitListUiState, HabitListIntent> { state, _ ->
    try {
        delay(600)
        val filterCategories = listOf("health", "nutrition", "mindfulness")
        val habits = repository.getUserHabits(state.selectedCategoryId).map { habit ->
            HabitWithCompletions(habit, repository.getCompletions(habit.id))
        }
        val currentEpochDay = System.currentTimeMillis() / 86_400_000
        HabitListIntent.LoadHabitsResult.Success(
            habits = habits,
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
