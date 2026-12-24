package com.buildkt.habittrack.feature.today

import com.buildkt.habittrack.domain.HabitType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ParseAmountTest {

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
}
