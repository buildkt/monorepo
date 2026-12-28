package com.buildkt.habittrack.feature.timer

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.buildkt.habittrack.domain.DisplayAmount
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.displayAmount
import java.text.NumberFormat

/** A time as it's shown on Today: "45 s", "12 min", "1 h 30 min". */
@Composable
internal fun formatDuration(seconds: Long): String = when (val shown = displayAmount(seconds, HabitType.DURATION)) {
    is DisplayAmount.Seconds ->
        stringResource(id = R.string.habittrack_timer_seconds_amount, formatNumber(shown.value))
    is DisplayAmount.Minutes ->
        stringResource(id = R.string.habittrack_timer_minutes_amount, formatNumber(shown.value))
    is DisplayAmount.Hours ->
        stringResource(id = R.string.habittrack_timer_hours_amount, formatNumber(shown.value))
    is DisplayAmount.HoursAndMinutes -> stringResource(
        id = R.string.habittrack_timer_hours_minutes_amount,
        formatNumber(shown.hours),
        formatNumber(shown.minutes),
    )
    is DisplayAmount.Milliliters,
    is DisplayAmount.Liters,
    is DisplayAmount.Count -> error("Not a duration: $shown")
}

@Composable
private fun formatNumber(number: Long): String =
    NumberFormat.getNumberInstance(LocalConfiguration.current.locales[0]).format(number)
