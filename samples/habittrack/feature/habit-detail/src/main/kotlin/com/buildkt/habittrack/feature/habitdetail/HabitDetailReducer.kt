package com.buildkt.habittrack.feature.habitdetail

import com.buildkt.habittrack.domain.MAX_AMOUNT_LENGTH
import com.buildkt.habittrack.domain.editableAmount
import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val HabitDetailReducer: Reducer<HabitDetailUiState, HabitDetailIntent> = Reducer { state, intent ->
    when (intent) {
        // The days stay on screen while they're read again
        is HabitDetailIntent.Load -> state.copy(habitId = intent.habitId, loadError = null)

        is HabitDetailIntent.LoadResult.Success -> state.copy(history = intent.history)

        // While the habit is being deleted, not finding it is what should happen
        is HabitDetailIntent.LoadResult.Failure -> if (state.deletion == HabitDeletion.DELETING) {
            state
        } else {
            state.copy(loadError = intent.error)
        }

        is HabitDetailIntent.RangeSelected -> state.copy(range = intent.range)

        is HabitDetailIntent.DaySelected -> state.copy(
            selectedDate = intent.date,
            entries = state.entries.takeIf { state.selectedDate == intent.date },
        )

        is HabitDetailIntent.EntriesLoaded -> if (state.selectedDate == intent.date) {
            state.copy(entries = intent.entries)
        } else {
            state
        }

        is HabitDetailIntent.AddEntry -> state.copy(
            editor = state.selectedDate?.let { EntryEditorUiState(date = it) },
        )

        is HabitDetailIntent.EntryClicked -> state.copy(
            editor = state.history?.let { history ->
                EntryEditorUiState(
                    date = intent.entry.date,
                    entry = intent.entry,
                    text = editableAmount(intent.entry.amount, history.habit.type),
                )
            },
        )

        is HabitDetailIntent.EntryTextChanged -> state.copy(
            editor = state.editor?.copy(text = intent.text.take(MAX_AMOUNT_LENGTH), error = null),
        )

        is HabitDetailIntent.EntrySaved -> state.copy(editor = state.editor?.copy(error = null, isSaving = true))

        is HabitDetailIntent.EntryEditorDismissed -> state.copy(editor = null)

        is HabitDetailIntent.SaveEntryResult.Success -> state.copy(editor = state.editor?.takeUnless { it.isSaving })

        is HabitDetailIntent.SaveEntryResult.Failure -> if (state.editor?.isSaving == true) {
            state.copy(editor = state.editor.copy(error = intent.error, isSaving = false))
        } else {
            state.copy(snackbar = HabitDetailSnackbar.Failed(intent.error))
        }

        is HabitDetailIntent.EntryChanged -> state.copy(snackbar = intent.message)

        is HabitDetailIntent.UndoEntryDeleted -> state.copy(snackbar = null)

        // A newer message may already have replaced the dismissed one
        is HabitDetailIntent.SnackbarDismissed -> state.copy(
            snackbar = state.snackbar.takeUnless { it == intent.snackbar },
        )

        // Or the message would show again on the way back
        is HabitDetailIntent.EditHabit -> state.copy(snackbar = null)

        is HabitDetailIntent.DeleteHabitClicked -> state.copy(deletion = HabitDeletion.CONFIRMING)

        is HabitDetailIntent.DeleteHabitDismissed -> state.copy(deletion = HabitDeletion.NONE)

        is HabitDetailIntent.DeleteHabitConfirmed -> state.copy(deletion = HabitDeletion.DELETING)

        is HabitDetailIntent.DeleteHabitResult.Failure -> state.copy(
            deletion = HabitDeletion.NONE,
            snackbar = HabitDetailSnackbar.Failed(intent.error),
        )

        is HabitDetailIntent.DeleteHabitResult.Success,
        is HabitDetailIntent.EntryDeleted,
        is HabitDetailIntent.NavigateBack -> state
    }
}
