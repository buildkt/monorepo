package com.buildkt.habittrack.feature.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.buildkt.habittrack.domain.DisplayAmount
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.displayAmount
import com.buildkt.habittrack.domain.unitLabelFor
import java.text.NumberFormat

/** An amount of this habit as shown to the user: "250 ml", "1.25 L", "1 h 30 min", "3 pieces", "1". */
@Composable
internal fun Habit.format(amount: Long): String = when (val shown = displayAmount(amount, type)) {
    is DisplayAmount.Milliliters ->
        stringResource(id = R.string.habittrack_today_milliliters_amount, formatNumber(shown.value))
    is DisplayAmount.Liters ->
        stringResource(id = R.string.habittrack_today_liters_amount, formatNumber(shown.value))
    is DisplayAmount.Seconds ->
        stringResource(id = R.string.habittrack_today_seconds_amount, formatNumber(shown.value))
    is DisplayAmount.Minutes ->
        stringResource(id = R.string.habittrack_today_minutes_amount, formatNumber(shown.value))
    is DisplayAmount.Hours ->
        stringResource(id = R.string.habittrack_today_hours_amount, formatNumber(shown.value))
    is DisplayAmount.HoursAndMinutes -> stringResource(
        id = R.string.habittrack_today_hours_minutes_amount,
        formatNumber(shown.hours),
        formatNumber(shown.minutes),
    )
    is DisplayAmount.Count -> unitLabelFor(shown.value)
        ?.let { stringResource(id = R.string.habittrack_today_number_amount, formatNumber(shown.value), it) }
        ?: formatNumber(shown.value)
}

/** Like [format], leaving out the unit when the habit's own label would repeat it: "1 of 3 pieces". */
@Composable
internal fun Habit.formatShort(amount: Long): String =
    if (type == HabitType.NUMBER) copy(unitLabel = null).format(amount) else format(amount)

/** In the user's locale, and exact: it keeps up to three decimals, and no amount has more. */
@Composable
private fun formatNumber(number: Number): String =
    NumberFormat.getNumberInstance(LocalConfiguration.current.locales[0]).format(number)
