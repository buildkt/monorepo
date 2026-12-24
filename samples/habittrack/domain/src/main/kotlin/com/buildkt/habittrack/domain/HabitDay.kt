package com.buildkt.habittrack.domain

import java.time.LocalDate

/**
 * A habit's result on one day.
 *
 * @property goal The goal in effect that day, or `null` before the habit's first goal.
 */
data class HabitDay(val date: LocalDate, val total: Long, val goal: Long?) {

    val isGoalMet: Boolean get() = goal != null && total >= goal
}
