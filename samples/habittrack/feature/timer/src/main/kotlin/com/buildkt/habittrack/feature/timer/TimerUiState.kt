package com.buildkt.habittrack.feature.timer

import com.buildkt.habittrack.domain.ActiveTimer
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit

/**
 * @property session What's being timed, or `null` until it's read.
 * @property loadError Why the session couldn't be read, or `null`.
 * @property isConfirmingDiscard Whether the user is being asked to confirm.
 * @property isEnding Whether the session is being logged or discarded.
 * @property actionError Why the last action failed, to show at the bottom, or `null`.
 */
data class TimerUiState(
    val habitId: String = "",
    val session: TimerSession? = null,
    val loadError: AppError? = null,
    val isConfirmingDiscard: Boolean = false,
    val isEnding: Boolean = false,
    val actionError: AppError? = null,
)

/**
 * @property timer The session in progress, or `null` before it starts.
 * @property elapsedSeconds The session's time so far.
 * @property loggedSeconds What was already logged on the day the session counts towards.
 */
data class TimerSession(val habit: Habit, val timer: ActiveTimer?, val elapsedSeconds: Long, val loggedSeconds: Long,) {

    /** The day's total if the session finished now. */
    val totalSeconds: Long get() = loggedSeconds + elapsedSeconds

    /** From 0 to 1, however far past the goal the total is. */
    val progress: Float get() = (totalSeconds.toFloat() / habit.dailyGoal).coerceIn(0f, 1f)

    val isGoalMet: Boolean get() = totalSeconds >= habit.dailyGoal
}
