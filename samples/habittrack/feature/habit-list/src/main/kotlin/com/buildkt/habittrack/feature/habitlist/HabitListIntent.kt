package com.buildkt.habittrack.feature.habitlist

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit

sealed interface HabitListIntent {

    /** Starts observing the habits, or starts again after a failure. */
    data object Load : HabitListIntent

    sealed interface LoadResult : HabitListIntent {
        data class Success(val habits: HabitLists) : LoadResult
        data class Failure(val error: AppError) : LoadResult
    }

    /** An active habit was dropped at [toIndex]. */
    data class HabitMoved(val habitId: String, val toIndex: Int) : HabitListIntent

    /** The move couldn't be saved, so the habits go back to [previous], their order before it. */
    data class HabitMoveFailed(val error: AppError, val previous: List<Habit>) : HabitListIntent

    data class Archive(val habitId: String) : HabitListIntent

    data class Restore(val habitId: String) : HabitListIntent

    /** Something the user should know about [Archive] or [Restore]. */
    data class MessageReceived(val message: HabitListMessage) : HabitListIntent

    /** [message] left the screen. */
    data class MessageDismissed(val message: HabitListMessage) : HabitListIntent

    data class HabitSelected(val habitId: String) : HabitListIntent
}
