package com.buildkt.habittrack.feature.today

import com.buildkt.habittrack.domain.AppError

sealed interface TodayIntent {

    /** Starts observing today's habits, or starts again: today may have become another day. */
    data object Load : TodayIntent

    sealed interface LoadResult : TodayIntent {
        data class Success(val habits: List<HabitUiState>) : LoadResult
        data class Failure(val error: AppError) : LoadResult
    }

    data class QuickAdd(val habitId: String, val amount: Long) : TodayIntent

    data class OtherAmountClicked(val habitId: String) : TodayIntent

    data class OtherAmountChanged(val text: String) : TodayIntent

    data object OtherAmountSaved : TodayIntent

    data object OtherAmountDismissed : TodayIntent

    /** The outcome of [QuickAdd] or [OtherAmountSaved]. */
    sealed interface LogResult : TodayIntent {
        data class Success(val logged: TodaySnackbar.Logged) : LogResult
        data class Failure(val error: AppError) : LogResult
    }

    data class UndoLastEntry(val entryId: String) : TodayIntent

    data class UndoFailed(val error: AppError) : TodayIntent

    /** [snackbar] left the screen without its action being used. */
    data class SnackbarDismissed(val snackbar: TodaySnackbar) : TodayIntent

    /** Starts a new session, and then opens it. */
    data class StartTimer(val habitId: String) : TodayIntent

    data class StartTimerFailed(val error: AppError) : TodayIntent

    data class OpenTimer(val habitId: String) : TodayIntent

    data object AddHabit : TodayIntent

    data class HabitSelected(val habitId: String) : TodayIntent

    data object OpenSettings : TodayIntent
}
