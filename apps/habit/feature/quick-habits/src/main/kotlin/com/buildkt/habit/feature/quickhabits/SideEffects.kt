package com.buildkt.habit.feature.quickhabits

import com.buildkt.habit.domain.repository.PredefinedHabitRepository
import com.buildkt.mvi.sideEffect

/**
 * A side effect that loads predefined habits from the given [repository].
 *
 * It fetches all habits if the search query in the current [QuickHabitsUiState] is blank.
 * Otherwise, it performs a search based on the query.
 *
 * On success, it dispatches a [QuickHabitsIntent.LoadPredefinedHabitsResult.Success] with the loaded habits.
 * On failure, it dispatches a [QuickHabitsIntent.LoadPredefinedHabitsResult.Failure] with the error message.
 *
 * @param repository The repository to fetch predefined habits from.
 * @return A [SideEffect] that can be used in a MVI architecture.
 */
fun loadPredefinedHabits(repository: PredefinedHabitRepository) = searchInPredefinedHabits(repository = repository)

/**
 * Searches for predefined habits based on the query in the current UI state.
 *
 * This side effect is triggered to filter the list of predefined habits. If the search query
 * is blank, it fetches all predefined habits. Otherwise, it performs a search using the
 * provided query. The operation is performed on the IO dispatcher.
 *
 * On success, it emits a [QuickHabitsIntent.LoadPredefinedHabitsResult.Success] with the
 * resulting list of habits. On failure, it emits a
 * [QuickHabitsIntent.LoadPredefinedHabitsResult.Failure] with an error message.
 *
 * @param repository The repository for accessing predefined habit data.
 * @return A [sideEffect] that encapsulates the search logic.
 */
fun searchInPredefinedHabits(
    repository: PredefinedHabitRepository
) = sideEffect<QuickHabitsUiState, QuickHabitsIntent> { state, _ ->
    try {
        val habits = when {
            state.query.isBlank() -> repository.getHabits()
            else -> repository.searchHabits(query = state.query)
        }

        QuickHabitsIntent.LoadPredefinedHabitsResult.Success(habits = habits)
    } catch (e: Exception) {
        QuickHabitsIntent.LoadPredefinedHabitsResult.Failure(message = e.message.orEmpty())
    }
}
