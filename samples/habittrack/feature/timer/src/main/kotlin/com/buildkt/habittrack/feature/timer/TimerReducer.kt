package com.buildkt.habittrack.feature.timer

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val TimerReducer: Reducer<TimerUiState, TimerIntent> = Reducer { state, intent ->
    when (intent) {
        is TimerIntent.Load -> state.copy(habitId = intent.habitId, loadError = null)

        // An ending session keeps its last time while the screen closes, instead of going back to zero
        is TimerIntent.LoadResult.Success -> if (state.isEnding) state else state.copy(session = intent.session)

        is TimerIntent.LoadResult.Failure -> state.copy(loadError = intent.error)

        is TimerIntent.Finish -> state.copy(isEnding = true)

        is TimerIntent.Discard -> state.copy(isConfirmingDiscard = true)

        is TimerIntent.DiscardDismissed -> state.copy(isConfirmingDiscard = false)

        is TimerIntent.DiscardConfirmed -> state.copy(isConfirmingDiscard = false, isEnding = true)

        is TimerIntent.ActionFailed -> state.copy(isEnding = false, actionError = intent.error)

        is TimerIntent.ActionErrorDismissed -> state.copy(actionError = null)

        is TimerIntent.Start,
        is TimerIntent.Pause,
        is TimerIntent.SessionEnded,
        is TimerIntent.NavigateBack -> state
    }
}
