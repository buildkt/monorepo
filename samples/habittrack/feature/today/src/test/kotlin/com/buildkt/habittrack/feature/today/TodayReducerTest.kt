package com.buildkt.habittrack.feature.today

import com.buildkt.habittrack.domain.AppError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TodayReducerTest {

    private val habits = listOf(HabitUiState(habit = water, total = 500))

    private val loaded = TodayUiState(habits = habits)

    private val error = AppError.Local(AppError.LocalType.IO_ERROR)

    private val logged = TodaySnackbar.Logged(entryId = "e1", habit = water, amount = 250)

    private fun reduce(state: TodayUiState, vararg intents: TodayIntent) = intents.fold(state, TodayReducer::reduce)

    @Test
    fun `progress stops at the goal`() {
        assertEquals(0.25f, HabitUiState(habit = water, total = 500).progress)
        assertFalse(HabitUiState(habit = water, total = 1_999).isGoalMet)

        assertEquals(1f, HabitUiState(habit = water, total = 5_000).progress)
        assertTrue(HabitUiState(habit = water, total = 2_000).isGoalMet)
    }

    @Test
    fun `loading again keeps the habits on screen and clears the error`() {
        assertEquals(loaded, reduce(loaded.copy(loadError = error), TodayIntent.Load))
        assertEquals(loaded, reduce(loaded.copy(snackbar = TodaySnackbar.Failed(error)), TodayIntent.Load))
        assertEquals(loaded, reduce(TodayUiState(), TodayIntent.LoadResult.Success(habits)))
        assertEquals(error, reduce(TodayUiState(), TodayIntent.LoadResult.Failure(error)).loadError)
    }

    @Test
    fun `the sheet opens empty for the habit, and closes`() {
        val open = reduce(loaded, TodayIntent.OtherAmountClicked(water.id))

        assertEquals(OtherAmountUiState(habit = water), open.otherAmount)
        assertNull(reduce(open, TodayIntent.OtherAmountDismissed).otherAmount)
        assertNull(reduce(loaded, TodayIntent.OtherAmountClicked("deleted")).otherAmount)
    }

    @Test
    fun `typing clears the error and has a length limit`() {
        val invalid = loaded.copy(otherAmount = OtherAmountUiState(habit = water, text = "0", error = error))

        assertEquals(
            OtherAmountUiState(habit = water, text = "1234567"),
            reduce(invalid, TodayIntent.OtherAmountChanged("123456789")).otherAmount,
        )
    }

    @Test
    fun `saving the sheet closes it, or keeps it open with the error`() {
        val saving = reduce(loaded, TodayIntent.OtherAmountClicked(water.id), TodayIntent.OtherAmountSaved)
        assertEquals(true, saving.otherAmount?.isSaving)

        val saved = reduce(saving, TodayIntent.LogResult.Success(logged))
        assertEquals(loaded.copy(snackbar = logged), saved)

        val failed = reduce(saving, TodayIntent.LogResult.Failure(error))
        assertEquals(OtherAmountUiState(habit = water, error = error), failed.otherAmount)
        assertNull(failed.snackbar)
    }

    @Test
    fun `a quick add finishing leaves a sheet opened since then alone`() {
        val open = reduce(loaded, TodayIntent.OtherAmountClicked(water.id))

        assertEquals(open.otherAmount, reduce(open, TodayIntent.LogResult.Success(logged)).otherAmount)
        assertEquals(TodaySnackbar.Failed(error), reduce(open, TodayIntent.LogResult.Failure(error)).snackbar)
    }

    @Test
    fun `dismissing a message doesn't remove a newer one`() {
        val newer = logged.copy(entryId = "e2")

        assertNull(reduce(loaded.copy(snackbar = logged), TodayIntent.SnackbarDismissed(logged)).snackbar)
        assertEquals(newer, reduce(loaded.copy(snackbar = newer), TodayIntent.SnackbarDismissed(logged)).snackbar)
    }

    @Test
    fun `undo hides the message, and shows an error if it fails`() {
        val undone = reduce(loaded.copy(snackbar = logged), TodayIntent.UndoLastEntry("e1"))

        assertNull(undone.snackbar)
        assertEquals(TodaySnackbar.Failed(error), reduce(undone, TodayIntent.UndoFailed(error)).snackbar)
    }

    @Test
    fun `opening another screen hides the message, so it does not show again on the way back`() {
        listOf(TodayIntent.OpenSettings, TodayIntent.AddHabit, TodayIntent.HabitSelected(water.id)).forEach { intent ->
            assertNull(reduce(loaded.copy(snackbar = logged), intent).snackbar)
        }
    }
}
