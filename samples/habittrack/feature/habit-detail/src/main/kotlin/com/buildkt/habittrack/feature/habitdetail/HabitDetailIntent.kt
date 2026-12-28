package com.buildkt.habittrack.feature.habitdetail

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.HabitEntry
import java.time.LocalDate

sealed interface HabitDetailIntent {

    /** Starts observing the habit and its days, or starts again: today may have become another day. */
    data class Load(val habitId: String) : HabitDetailIntent

    sealed interface LoadResult : HabitDetailIntent {
        data class Success(val history: HabitHistory) : LoadResult
        data class Failure(val error: AppError) : LoadResult
    }

    data class RangeSelected(val range: HistoryRange) : HabitDetailIntent

    /** Lists the entries of [date]. Also sent when the screen opens, and when a new day starts, for today. */
    data class DaySelected(val date: LocalDate) : HabitDetailIntent

    data class EntriesLoaded(val date: LocalDate, val entries: List<HabitEntry>) : HabitDetailIntent

    data object AddEntry : HabitDetailIntent

    data class EntryClicked(val entry: HabitEntry) : HabitDetailIntent

    data class EntryTextChanged(val text: String) : HabitDetailIntent

    data object EntrySaved : HabitDetailIntent

    data object EntryEditorDismissed : HabitDetailIntent

    /** The outcome of [EntrySaved]. */
    sealed interface SaveEntryResult : HabitDetailIntent {
        data object Success : SaveEntryResult
        data class Failure(val error: AppError) : SaveEntryResult
    }

    data class EntryDeleted(val entry: HabitEntry) : HabitDetailIntent

    data class UndoEntryDeleted(val entry: HabitEntry) : HabitDetailIntent

    /** The outcome of [EntryDeleted] or [UndoEntryDeleted], as the message to show. */
    data class EntryChanged(val message: HabitDetailSnackbar) : HabitDetailIntent

    /** [snackbar] left the screen without its action being used. */
    data class SnackbarDismissed(val snackbar: HabitDetailSnackbar) : HabitDetailIntent

    data object EditHabit : HabitDetailIntent

    /** Asks the user to confirm. */
    data object DeleteHabitClicked : HabitDetailIntent

    data object DeleteHabitDismissed : HabitDetailIntent

    data object DeleteHabitConfirmed : HabitDetailIntent

    sealed interface DeleteHabitResult : HabitDetailIntent {
        data object Success : DeleteHabitResult
        data class Failure(val error: AppError) : DeleteHabitResult
    }

    data object NavigateBack : HabitDetailIntent
}
