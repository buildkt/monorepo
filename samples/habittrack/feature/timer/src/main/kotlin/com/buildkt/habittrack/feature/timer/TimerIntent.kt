package com.buildkt.habittrack.feature.timer

import com.buildkt.habittrack.domain.AppError

sealed interface TimerIntent {

    /** Starts observing the session, or stops while the screen [isVisible] no more: nobody would see it count. */
    data class Load(val habitId: String, val isVisible: Boolean = true) : TimerIntent

    /** Also sent every second while the session runs. */
    sealed interface LoadResult : TimerIntent {
        data class Success(val session: TimerSession) : LoadResult
        data class Failure(val error: AppError) : LoadResult
    }

    /** Starts a session, or resumes it. */
    data object Start : TimerIntent

    data object Pause : TimerIntent

    /** Logs the session's time. */
    data object Finish : TimerIntent

    /** Asks the user to confirm. */
    data object Discard : TimerIntent

    data object DiscardDismissed : TimerIntent

    data object DiscardConfirmed : TimerIntent

    /** The session was logged or discarded. */
    data object SessionEnded : TimerIntent

    data class ActionFailed(val error: AppError) : TimerIntent

    /** The message about the error left the screen. */
    data object ActionErrorDismissed : TimerIntent

    data object NavigateBack : TimerIntent
}
