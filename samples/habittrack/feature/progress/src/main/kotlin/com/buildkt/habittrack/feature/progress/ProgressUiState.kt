package com.buildkt.habittrack.feature.progress

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import java.time.LocalDate

/**
 * @property weeksAgo The chosen week: 0 is this one. Relative, so that this week stays this week when a new one starts.
 * @property week The week on screen, or `null` until it's read. It's still the previous one while another is read.
 * @property loadError Why the week couldn't be read, or `null`.
 */
data class ProgressUiState(val weeksAgo: Int = 0, val week: ProgressWeek? = null, val loadError: AppError? = null,)

/**
 * @property days The seven days, from the first day of the week where the user lives.
 * @property habits The active habits, in the user's order.
 */
data class ProgressWeek(val days: List<LocalDate>, val today: LocalDate, val habits: List<HabitWeek>)

/** @property days The habit's result on each day of the week, days still to come included. */
data class HabitWeek(val habit: Habit, val days: List<HabitDay>) {

    val daysMet: Int get() = days.count { it.isGoalMet }
}
