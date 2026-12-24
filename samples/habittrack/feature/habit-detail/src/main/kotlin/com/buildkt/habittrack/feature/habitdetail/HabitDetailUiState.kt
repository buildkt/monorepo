package com.buildkt.habittrack.feature.habitdetail

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.Streak
import com.buildkt.habittrack.domain.streak
import java.time.LocalDate

/**
 * @property history The habit and its days, or `null` until they're read.
 * @property loadError Why the habit or a day's entries couldn't be read, or `null`.
 * @property selectedDate The day whose entries are listed, or `null` until today is known.
 * @property entries The selected day's entries, latest first, or `null` until they're read.
 * @property editor The sheet that adds or edits an entry, or `null` while it's closed.
 * @property snackbar The message to show at the bottom, or `null`.
 */
data class HabitDetailUiState(
    val habitId: String = "",
    val history: HabitHistory? = null,
    val loadError: AppError? = null,
    val range: HistoryRange = HistoryRange.WEEK,
    val selectedDate: LocalDate? = null,
    val entries: List<HabitEntry>? = null,
    val editor: EntryEditorUiState? = null,
    val deletion: HabitDeletion = HabitDeletion.NONE,
    val snackbar: HabitDetailSnackbar? = null,
) {

    /** The days in the chart, up to today. */
    val chartDays: List<HabitDay> get() = history?.lastDays(range.days).orEmpty()

    val selectedDay: HabitDay? get() = chartDays.firstOrNull { it.date == selectedDate }
}

/** @property days Every day from the habit's first one to [today], in order. */
data class HabitHistory(val habit: Habit, val today: LocalDate, val days: List<HabitDay>) {

    val streak: Streak = days.streak(today)

    /** The last [count] days up to [today]. Those before the habit existed are empty and have no goal. */
    fun lastDays(count: Int): List<HabitDay> {
        val byDate = days.associateBy { it.date }

        return (count - 1 downTo 0).map { daysAgo ->
            val date = today.minusDays(daysAgo.toLong())
            byDate[date] ?: HabitDay(date = date, total = 0, goal = null)
        }
    }
}

/** How far back the chart goes, today included. */
enum class HistoryRange(val days: Int) { WEEK(7), MONTH(30) }

/** Deleting the habit: not asked for, waiting for the user to confirm, or under way. */
enum class HabitDeletion { NONE, CONFIRMING, DELETING }

/**
 * @property date The day the entry counts towards.
 * @property entry The entry being edited, as it was saved, or `null` for a new one.
 * @property text What the user typed, in the unit the sheet asks for: see
 * [com.buildkt.habittrack.domain.parseAmount].
 */
data class EntryEditorUiState(
    val date: LocalDate,
    val entry: HabitEntry? = null,
    val text: String = "",
    val error: AppError? = null,
    val isSaving: Boolean = false,
)

sealed interface HabitDetailSnackbar {

    /** An entry was deleted, and can be put back. */
    data class EntryDeleted(val entry: HabitEntry) : HabitDetailSnackbar

    data class Failed(val error: AppError) : HabitDetailSnackbar
}
