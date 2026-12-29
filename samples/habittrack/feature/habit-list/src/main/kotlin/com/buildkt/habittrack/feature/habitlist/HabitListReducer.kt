package com.buildkt.habittrack.feature.habitlist

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val HabitListReducer: Reducer<HabitListUiState, HabitListIntent> = Reducer { state, intent ->
    when (intent) {
        // The habits stay on screen while they're read again
        is HabitListIntent.Load -> state.copy(loadError = null)

        is HabitListIntent.LoadResult.Success -> state.copy(habits = intent.habits, loadError = null)

        is HabitListIntent.LoadResult.Failure -> state.copy(loadError = intent.error)

        // Before it's saved, or the habit would jump back for a moment when it's dropped
        is HabitListIntent.HabitMoved -> state.copy(
            habits = state.habits?.let { habits ->
                when (val fromIndex = habits.active.indexOfFirst { it.id == intent.habitId }) {
                    -1 -> habits
                    else -> habits.copy(active = habits.active.move(fromIndex = fromIndex, toIndex = intent.toIndex))
                }
            },
        )

        is HabitListIntent.HabitMoveFailed -> state.copy(
            habits = state.habits?.copy(active = intent.previous),
            message = HabitListMessage.Failed(intent.error),
        )

        is HabitListIntent.MessageReceived -> state.copy(message = intent.message)

        // A newer message may already have replaced the dismissed one
        is HabitListIntent.MessageDismissed -> state.copy(message = state.message.takeUnless { it == intent.message })

        // Or the message would show again on the way back
        is HabitListIntent.HabitSelected -> state.copy(message = null)

        is HabitListIntent.Archive,
        is HabitListIntent.Restore -> state
    }
}
