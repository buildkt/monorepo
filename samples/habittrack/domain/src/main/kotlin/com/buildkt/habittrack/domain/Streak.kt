package com.buildkt.habittrack.domain

import java.time.LocalDate

/** How many days in a row a habit's goal was met: up to now ([current]) and at most ([best]). */
data class Streak(val current: Int, val best: Int)

/**
 * The streak of these days, in any order. A day missing from the list breaks it, like a day that missed its goal.
 *
 * [today] counts once its goal is met, but doesn't break the streak while it's unfinished. Later days are ignored.
 */
fun List<HabitDay>.streak(today: LocalDate): Streak {
    val metDays = filter { it.isGoalMet && it.date <= today }.map { it.date }.sorted()

    var run = 0
    var best = 0
    var previous: LocalDate? = null
    for (date in metDays) {
        run = if (previous == date.minusDays(1)) run + 1 else 1
        best = maxOf(best, run)
        previous = date
    }

    val isOngoing = previous == today || previous == today.minusDays(1)
    return Streak(current = if (isOngoing) run else 0, best = best)
}
