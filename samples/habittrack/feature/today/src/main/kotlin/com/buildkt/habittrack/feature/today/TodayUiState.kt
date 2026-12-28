package com.buildkt.habittrack.feature.today

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit

/**
 * @property habits Today's habits in the user's order, or `null` until they're read.
 * @property loadError Why the habits couldn't be read, or `null`.
 * @property otherAmount The *Other amount* sheet, or `null` while it's closed.
 * @property snackbar The message to show at the bottom, or `null`.
 */
data class TodayUiState(
    val habits: List<HabitUiState>? = null,
    val loadError: AppError? = null,
    val otherAmount: OtherAmountUiState? = null,
    val snackbar: TodaySnackbar? = null,
)

/**
 * A habit with what was logged today, in its base unit.
 *
 * @property timer Its timer, or `null` when it can't be timed: it isn't measured in time, or another habit is being
 * timed.
 */
data class HabitUiState(val habit: Habit, val total: Long, val timer: TimerStatus? = null) {

    /** From 0 to 1, however far past the goal the total is. */
    val progress: Float get() = (total.toFloat() / habit.dailyGoal).coerceIn(0f, 1f)

    val isGoalMet: Boolean get() = total >= habit.dailyGoal
}

enum class TimerStatus { READY, RUNNING, PAUSED }

/**
 * @property text What the user typed, in the unit the sheet asks for: see
 * [com.buildkt.habittrack.domain.parseAmount].
 */
data class OtherAmountUiState(
    val habit: Habit,
    val text: String = "",
    val error: AppError? = null,
    val isSaving: Boolean = false,
)

sealed interface TodaySnackbar {

    /** An amount was logged, and can be undone. */
    data class Logged(val entryId: String, val habit: Habit, val amount: Long) : TodaySnackbar

    /** Something couldn't be logged or undone. */
    data class Failed(val error: AppError) : TodaySnackbar
}
