package com.buildkt.habittrack.domain

import java.time.Instant
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ValidationTest {

    private val habit = Habit(
        id = "h",
        name = "Reading",
        icon = HabitIcon.OTHER,
        type = HabitType.NUMBER,
        unitLabel = "pages",
        dailyGoal = 2_000,
        quickAddAmounts = listOf(500),
    )

    @Test
    fun `a complete habit is valid, with or without quick-add amounts`() {
        assertNull(habit.validate())
        assertNull(habit.copy(quickAddAmounts = emptyList()).validate())
    }

    @Test
    fun `a habit needs a name, a goal above zero and quick-add amounts above zero`() {
        assertEquals(AppError.ValidationError.EmptyName, habit.copy(name = "  ").validate())
        assertEquals(AppError.ValidationError.GoalNotPositive, habit.copy(dailyGoal = 0).validate())
        assertEquals(
            AppError.ValidationError.AmountNotPositive,
            habit.copy(quickAddAmounts = listOf(500, 0)).validate(),
        )
    }

    @Test
    fun `an entry needs an amount above zero`() {
        val entry = HabitEntry(
            id = "e",
            habitId = "h",
            amount = 1,
            date = LocalDate.of(2026, 1, 1),
            loggedAt = Instant.EPOCH,
        )

        assertNull(entry.validate())
        assertEquals(AppError.ValidationError.AmountNotPositive, entry.copy(amount = 0).validate())
    }
}
