package com.buildkt.habittrack.domain

import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class StreakTest {

    private val today = LocalDate.of(2026, 3, 2) // The day before is in another month

    private fun day(daysAgo: Long, total: Long = 10, goal: Long? = 10) =
        HabitDay(date = today.minusDays(daysAgo), total = total, goal = goal)

    @Test
    fun `no days is no streak`() {
        assertEquals(Streak(current = 0, best = 0), emptyList<HabitDay>().streak(today))
    }

    @Test
    fun `days in a row count, today included once met`() {
        assertEquals(Streak(current = 3, best = 3), listOf(day(2), day(1), day(0)).streak(today))
    }

    @Test
    fun `an unfinished today keeps the streak without counting`() {
        assertEquals(Streak(current = 2, best = 2), listOf(day(2), day(1), day(0, total = 4)).streak(today))
    }

    @Test
    fun `a missed day ends the current streak and keeps the best`() {
        val days = listOf(day(5), day(4), day(3), day(2, total = 9), day(1))

        assertEquals(Streak(current = 1, best = 3), days.streak(today))
    }

    @Test
    fun `missing yesterday leaves no current streak`() {
        assertEquals(Streak(current = 0, best = 2), listOf(day(3), day(2), day(1, total = 0)).streak(today))
    }

    @Test
    fun `a day absent from the list breaks the streak`() {
        assertEquals(Streak(current = 1, best = 2), listOf(day(4), day(3), day(1)).streak(today))
    }

    @Test
    fun `days before the first goal are ignored`() {
        assertEquals(Streak(current = 1, best = 1), listOf(day(2, goal = null), day(1)).streak(today))
    }

    @Test
    fun `each day is judged by its own goal`() {
        assertEquals(Streak(current = 2, best = 2), listOf(day(1, total = 5, goal = 5), day(0)).streak(today))
    }

    @Test
    fun `order doesn't matter and later days are ignored`() {
        assertEquals(Streak(current = 2, best = 2), listOf(day(0), day(-1), day(1)).streak(today))
    }
}
