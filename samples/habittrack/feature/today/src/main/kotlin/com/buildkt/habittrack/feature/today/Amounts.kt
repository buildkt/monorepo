package com.buildkt.habittrack.feature.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitType
import java.math.BigDecimal
import java.text.NumberFormat

private const val SECONDS_PER_MINUTE = 60L
private const val MINUTES_PER_HOUR = 60L
private const val MILLILITERS_PER_LITER = 1_000L

/**
 * What the user typed, in base units: milliliters are typed as such, durations in minutes, and numbers with up to two
 * decimals. `null` unless it's an amount above zero.
 *
 * Both `.` and `,` separate decimals. A number with more decimals is refused rather than rounded, so that "1,000" can't
 * be logged as 1.
 */
internal fun parseAmount(text: String, type: HabitType): Long? {
    val trimmed = text.trim()
    if (!trimmed.all { it.isDigit() || it == '.' || it == ',' }) return null

    val (unit, maxDecimals) = when (type) {
        HabitType.VOLUME -> 1L to 0
        HabitType.DURATION -> SECONDS_PER_MINUTE to 0
        HabitType.NUMBER -> 100L to 2
    }
    val number = trimmed.replace(oldChar = ',', newChar = '.').toBigDecimalOrNull() ?: return null
    if (number.scale() > maxDecimals) return null

    return number.multiply(BigDecimal.valueOf(unit)).toLong().takeIf { it > 0 }
}

/** An amount of this habit as shown to the user: "250 ml", "1.25 L", "1 h 30 min", "3 pieces". */
@Composable
internal fun Habit.format(amount: Long): String = when (type) {
    HabitType.VOLUME -> if (amount < MILLILITERS_PER_LITER) {
        stringResource(id = R.string.habittrack_today_milliliters_amount, formatNumber(amount))
    } else {
        stringResource(id = R.string.habittrack_today_liters_amount, formatNumber(amount, decimals = 3))
    }

    HabitType.DURATION -> formatDuration(seconds = amount)

    HabitType.NUMBER -> formatNumber(amount, decimals = 2).let { number ->
        if (unitLabel.isNullOrBlank()) {
            number
        } else {
            stringResource(id = R.string.habittrack_today_number_amount, number, unitLabel.orEmpty())
        }
    }
}

/** Like [format], leaving out the unit when the habit's own label would repeat it: "1 of 3 pieces". */
@Composable
internal fun Habit.formatShort(amount: Long): String =
    if (type == HabitType.NUMBER) formatNumber(amount, decimals = 2) else format(amount)

/** Leftover seconds are only shown under a minute, so a goal is never shown as reached too early. */
@Composable
private fun formatDuration(seconds: Long): String {
    val minutes = seconds / SECONDS_PER_MINUTE
    val hours = minutes / MINUTES_PER_HOUR
    val minutesLeft = minutes % MINUTES_PER_HOUR

    return when {
        seconds in 1 until SECONDS_PER_MINUTE ->
            stringResource(id = R.string.habittrack_today_seconds_amount, formatNumber(seconds))
        hours == 0L -> stringResource(id = R.string.habittrack_today_minutes_amount, formatNumber(minutes))
        minutesLeft == 0L -> stringResource(id = R.string.habittrack_today_hours_amount, formatNumber(hours))
        else -> stringResource(
            id = R.string.habittrack_today_hours_minutes_amount,
            formatNumber(hours),
            formatNumber(minutesLeft),
        )
    }
}

/** [amount], whose last [decimals] digits are decimals, in the user's locale. It's always exact. */
@Composable
private fun formatNumber(amount: Long, decimals: Int = 0): String {
    return NumberFormat.getNumberInstance(LocalConfiguration.current.locales[0])
        .apply { maximumFractionDigits = decimals }
        .format(BigDecimal.valueOf(amount, decimals))
}
