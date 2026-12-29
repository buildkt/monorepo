package com.buildkt.habittrack.domain

import java.math.BigDecimal

private const val SECONDS_PER_MINUTE = 60L
private const val MINUTES_PER_HOUR = 60L
private const val MILLILITERS_PER_LITER = 1_000L
private const val LITER_DECIMALS = 3
private const val NUMBER_DECIMALS = 2

/** Enough characters for any daily amount, and far from overflowing once converted to base units. */
const val MAX_AMOUNT_LENGTH = 7

/**
 * What the user typed, in base units: milliliters are typed as such, durations in minutes, and numbers with up to two
 * decimals. `null` unless it's an amount above zero.
 *
 * Both `.` and `,` separate decimals. A number with more decimals is refused rather than rounded, so that "1,000" can't
 * be logged as 1.
 */
fun parseAmount(text: String, type: HabitType): Long? {
    val trimmed = text.trim()
    if (!trimmed.all { it.isDigit() || it == '.' || it == ',' }) return null

    val (unit, maxDecimals) = when (type) {
        HabitType.VOLUME -> 1L to 0
        HabitType.DURATION -> SECONDS_PER_MINUTE to 0
        HabitType.NUMBER -> 100L to NUMBER_DECIMALS
    }
    val number = trimmed.replace(oldChar = ',', newChar = '.').toBigDecimalOrNull() ?: return null
    if (number.scale() > maxDecimals) return null

    return number.multiply(BigDecimal.valueOf(unit)).toLong().takeIf { it > 0 }
}

/** [amount] as the user would type it, for [parseAmount] to read back. Seconds over a whole minute are left out. */
fun editableAmount(amount: Long, type: HabitType): String = when (type) {
    HabitType.VOLUME -> amount.toString()
    HabitType.DURATION -> (amount / SECONDS_PER_MINUTE).toString()
    HabitType.NUMBER -> BigDecimal.valueOf(amount, NUMBER_DECIMALS).stripTrailingZeros().toPlainString()
}

/** An amount in the units it's shown in. The UI adds their names and formats the numbers, which are exact. */
sealed interface DisplayAmount {
    data class Milliliters(val value: Long) : DisplayAmount
    data class Liters(val value: BigDecimal) : DisplayAmount
    data class Seconds(val value: Long) : DisplayAmount
    data class Minutes(val value: Long) : DisplayAmount
    data class Hours(val value: Long) : DisplayAmount
    data class HoursAndMinutes(val hours: Long, val minutes: Long) : DisplayAmount

    /** Of whatever the habit counts: see [Habit.unitLabel]. */
    data class Count(val value: BigDecimal) : DisplayAmount
}

/**
 * What to write after [count] of this habit, or `null` for only the number. The user gives the unit in the plural
 * ("pieces"), and there's no telling its singular, so a count of one goes without: "1", not "1 pieces".
 */
fun Habit.unitLabelFor(count: BigDecimal): String? =
    unitLabel?.takeIf { it.isNotBlank() && count.compareTo(BigDecimal.ONE) != 0 }

/**
 * The units to show [amount] in. Leftover seconds are only shown under a minute, so a goal is never shown as reached
 * too early.
 */
fun displayAmount(amount: Long, type: HabitType): DisplayAmount = when (type) {
    HabitType.VOLUME -> if (amount < MILLILITERS_PER_LITER) {
        DisplayAmount.Milliliters(amount)
    } else {
        DisplayAmount.Liters(BigDecimal.valueOf(amount, LITER_DECIMALS))
    }

    HabitType.DURATION -> {
        val minutes = amount / SECONDS_PER_MINUTE
        val hours = minutes / MINUTES_PER_HOUR
        val minutesLeft = minutes % MINUTES_PER_HOUR
        when {
            amount in 1 until SECONDS_PER_MINUTE -> DisplayAmount.Seconds(amount)
            hours == 0L -> DisplayAmount.Minutes(minutes)
            minutesLeft == 0L -> DisplayAmount.Hours(hours)
            else -> DisplayAmount.HoursAndMinutes(hours = hours, minutes = minutesLeft)
        }
    }

    HabitType.NUMBER -> DisplayAmount.Count(BigDecimal.valueOf(amount, NUMBER_DECIMALS))
}
