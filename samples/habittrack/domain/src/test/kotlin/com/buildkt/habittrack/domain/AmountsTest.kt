package com.buildkt.habittrack.domain

import java.math.BigDecimal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AmountsTest {

    @Test
    fun `each type is read in its own unit`() {
        assertEquals(330, parseAmount("330", HabitType.VOLUME))
        assertEquals(900, parseAmount("15", HabitType.DURATION))
        assertEquals(200, parseAmount("2", HabitType.NUMBER))
    }

    @Test
    fun `numbers take up to two decimals, with a point or a comma`() {
        assertEquals(50, parseAmount("0.5", HabitType.NUMBER))
        assertEquals(525, parseAmount(" 5,25 ", HabitType.NUMBER))
        assertEquals(50, parseAmount(".5", HabitType.NUMBER))
        assertNull(parseAmount("1,000", HabitType.NUMBER))
    }

    @Test
    fun `volumes and durations are whole numbers`() {
        assertNull(parseAmount("1.5", HabitType.VOLUME))
        assertNull(parseAmount("1,5", HabitType.DURATION))
    }

    @Test
    fun `anything but an amount above zero is refused`() {
        listOf("", " ", "0", "0.00", "-1", "+1", "1e5", ".", "1.2.3", "abc").forEach { text ->
            assertNull(parseAmount(text, HabitType.NUMBER), "\"$text\"")
        }
    }

    @Test
    fun `an amount to edit is read back as the same amount`() {
        assertEquals("330", editableAmount(330, HabitType.VOLUME))
        assertEquals("15", editableAmount(900, HabitType.DURATION))
        assertEquals("20", editableAmount(2_000, HabitType.NUMBER))
        assertEquals("5.25", editableAmount(525, HabitType.NUMBER))
        assertEquals("0.5", editableAmount(50, HabitType.NUMBER))
    }

    @Test
    fun `volumes are shown in liters from a thousand milliliters`() {
        assertEquals(DisplayAmount.Milliliters(999), displayAmount(999, HabitType.VOLUME))
        assertEquals(DisplayAmount.Liters(BigDecimal("1.250")), displayAmount(1_250, HabitType.VOLUME))
    }

    @Test
    fun `one goes without its unit, whose singular isn't known`() {
        val fruit = Habit(
            id = "fruit",
            name = "Fruit",
            icon = HabitIcon.FRUIT,
            type = HabitType.NUMBER,
            unitLabel = "pieces",
            dailyGoal = 300,
            quickAddAmounts = emptyList(),
        )
        val shown = listOf(0L, 50L, 100L, 150L, 300L).associateWith { amount ->
            fruit.unitLabelFor((displayAmount(amount, fruit.type) as DisplayAmount.Count).value)
        }

        assertEquals(mapOf(0L to "pieces", 50L to "pieces", 100L to null, 150L to "pieces", 300L to "pieces"), shown)
        assertNull(fruit.copy(unitLabel = " ").unitLabelFor(BigDecimal.TEN))
    }

    @Test
    fun `durations are never rounded up`() {
        assertEquals(DisplayAmount.Minutes(0), displayAmount(0, HabitType.DURATION))
        assertEquals(DisplayAmount.Seconds(59), displayAmount(59, HabitType.DURATION))
        assertEquals(DisplayAmount.Minutes(9), displayAmount(599, HabitType.DURATION))
        assertEquals(DisplayAmount.Hours(2), displayAmount(7_200, HabitType.DURATION))
        assertEquals(DisplayAmount.HoursAndMinutes(1, 30), displayAmount(5_400, HabitType.DURATION))
    }

    @Test
    fun `numbers are shown exactly`() {
        assertEquals(DisplayAmount.Count(BigDecimal("5.25")), displayAmount(525, HabitType.NUMBER))
    }
}
