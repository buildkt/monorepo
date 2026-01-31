package com.buildkt.feature.habit.presentation.quickhabits

import com.buildkt.feature.habit.domain.HabitRepository
import com.buildkt.feature.habit.domain.HabitType
import com.buildkt.mvi.sideEffect
import kotlinx.coroutines.delay

fun loadPredefinedHabits(repository: HabitRepository) =
    sideEffect<QuickHabitsUiState, QuickHabitsIntent> { state, _ ->
        try {
            delay(600)
            val habits = repository.getPredefinedHabits(state.selectedHabitType)
                .let { list ->
                    if (state.searchQuery.isBlank()) list
                    else repository.searchPredefinedHabits(state.searchQuery, state.selectedHabitType)
                }
            QuickHabitsIntent.LoadPredefinedHabitsResult.Success(habits = habits)
        } catch (e: Exception) {
            QuickHabitsIntent.LoadPredefinedHabitsResult.Failure(message = e.message.orEmpty())
        }
    }
