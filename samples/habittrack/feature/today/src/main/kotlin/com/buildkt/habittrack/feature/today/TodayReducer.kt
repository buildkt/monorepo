package com.buildkt.habittrack.feature.today

import com.buildkt.habittrack.domain.MAX_AMOUNT_LENGTH
import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val TodayReducer: Reducer<TodayUiState, TodayIntent> = Reducer { state, intent ->
    when (intent) {
        // The habits stay on screen while they're read again. A message from before the user left, perhaps to another
        // tab, is old news.
        is TodayIntent.Load -> state.copy(loadError = null, snackbar = null)

        is TodayIntent.LoadResult.Success -> state.copy(habits = intent.habits, loadError = null)

        is TodayIntent.LoadResult.Failure -> state.copy(loadError = intent.error)

        is TodayIntent.OtherAmountClicked -> state.copy(
            otherAmount = state.habit(intent.habitId)?.let { OtherAmountUiState(habit = it) },
        )

        is TodayIntent.OtherAmountChanged -> state.copy(
            otherAmount = state.otherAmount?.copy(text = intent.text.take(MAX_AMOUNT_LENGTH), error = null),
        )

        is TodayIntent.OtherAmountSaved -> state.copy(
            otherAmount = state.otherAmount?.copy(error = null, isSaving = true),
        )

        is TodayIntent.OtherAmountDismissed -> state.copy(otherAmount = null)

        is TodayIntent.LogResult.Success -> state.copy(
            otherAmount = state.otherAmount?.takeUnless { it.isSaving },
            snackbar = intent.logged,
        )

        is TodayIntent.LogResult.Failure -> if (state.otherAmount?.isSaving == true) {
            state.copy(otherAmount = state.otherAmount.copy(error = intent.error, isSaving = false))
        } else {
            state.copy(snackbar = TodaySnackbar.Failed(intent.error))
        }

        is TodayIntent.UndoLastEntry -> state.copy(snackbar = null)

        is TodayIntent.UndoFailed -> state.copy(snackbar = TodaySnackbar.Failed(intent.error))

        is TodayIntent.StartTimerFailed -> state.copy(snackbar = TodaySnackbar.Failed(intent.error))

        // A newer message may already have replaced the dismissed one
        is TodayIntent.SnackbarDismissed -> state.copy(snackbar = state.snackbar.takeUnless { it == intent.snackbar })

        // Or the message would show again on the way back
        is TodayIntent.AddHabit,
        is TodayIntent.HabitSelected,
        is TodayIntent.OpenTimer,
        is TodayIntent.OpenSettings -> state.copy(snackbar = null)

        is TodayIntent.QuickAdd,
        is TodayIntent.StartTimer -> state
    }
}

internal fun TodayUiState.habit(id: String) = habits?.firstOrNull { it.habit.id == id }?.habit
