package com.buildkt.feature.habit.presentation.analytics

import com.buildkt.feature.habit.domain.HabitRepository
import com.buildkt.mvi.sideEffect
import kotlinx.coroutines.delay

fun loadAnalytics(repository: HabitRepository) =
    sideEffect<AnalyticsUiState, AnalyticsIntent> { state, _ ->
        try {
            delay(500)
            val habits = repository.getUserHabits(null)
            val selectedId = state.selectedHabitId ?: habits.firstOrNull()?.id
            val analytics = repository.getAnalytics(selectedId)
            AnalyticsIntent.LoadAnalyticsResult.Success(
                analytics = analytics,
                habits = habits,
            )
        } catch (e: Exception) {
            AnalyticsIntent.LoadAnalyticsResult.Failure(message = e.message.orEmpty())
        }
    }
