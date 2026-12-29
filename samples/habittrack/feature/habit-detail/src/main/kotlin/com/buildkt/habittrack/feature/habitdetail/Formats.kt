package com.buildkt.habittrack.feature.habitdetail

import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.buildkt.habittrack.domain.DisplayAmount
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.displayAmount
import com.buildkt.habittrack.domain.unitLabelFor
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle

/** An amount of this habit as shown to the user: "250 ml", "1.25 L", "1 h 30 min", "3 pieces", "1". */
@Composable
internal fun Habit.format(amount: Long): String = when (val shown = displayAmount(amount, type)) {
    is DisplayAmount.Milliliters ->
        stringResource(id = R.string.habittrack_habit_detail_milliliters_amount, formatNumber(shown.value))
    is DisplayAmount.Liters ->
        stringResource(id = R.string.habittrack_habit_detail_liters_amount, formatNumber(shown.value))
    is DisplayAmount.Seconds ->
        stringResource(id = R.string.habittrack_habit_detail_seconds_amount, formatNumber(shown.value))
    is DisplayAmount.Minutes ->
        stringResource(id = R.string.habittrack_habit_detail_minutes_amount, formatNumber(shown.value))
    is DisplayAmount.Hours ->
        stringResource(id = R.string.habittrack_habit_detail_hours_amount, formatNumber(shown.value))
    is DisplayAmount.HoursAndMinutes -> stringResource(
        id = R.string.habittrack_habit_detail_hours_minutes_amount,
        formatNumber(shown.hours),
        formatNumber(shown.minutes),
    )
    is DisplayAmount.Count -> unitLabelFor(shown.value)
        ?.let { stringResource(id = R.string.habittrack_habit_detail_number_amount, formatNumber(shown.value), it) }
        ?: formatNumber(shown.value)
}

/** A day's total, with its goal when it had one: "1.25 L of 2 L", "1 of 3 pieces". */
@Composable
internal fun Habit.formatTotal(day: HabitDay): String {
    val goal = day.goal ?: return format(day.total)
    val total = if (type == HabitType.NUMBER) copy(unitLabel = null).format(day.total) else format(day.total)

    return stringResource(id = R.string.habittrack_habit_detail_progress_text, total, format(goal))
}

/** In the user's locale, and exact: it keeps up to three decimals, and no amount has more. */
@Composable
private fun formatNumber(number: Number): String =
    NumberFormat.getNumberInstance(LocalConfiguration.current.locales[0]).format(number)

/** "Today", or the date with its weekday. */
@Composable
internal fun LocalDate.formatDay(today: LocalDate): String =
    if (this == today) stringResource(id = R.string.habittrack_habit_detail_today_label) else formatLong()

/** "Monday, March 2" */
@Composable
internal fun LocalDate.formatLong(): String = format(DateUtils.FORMAT_SHOW_WEEKDAY)

/** "Mar 2" */
@Composable
internal fun LocalDate.formatShort(): String = format(DateUtils.FORMAT_ABBREV_MONTH)

@Composable
private fun LocalDate.format(flags: Int): String {
    // Noon, as midnight doesn't exist on every day in every time zone
    val millis = atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    return DateUtils.formatDateTime(
        LocalContext.current,
        millis,
        flags or DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_NO_YEAR,
    )
}

/** "Mon" */
@Composable
internal fun LocalDate.formatWeekday(): String =
    dayOfWeek.getDisplayName(TextStyle.SHORT_STANDALONE, LocalConfiguration.current.locales[0])

/** The time the entry was logged, or the date when that was on another day. */
@Composable
internal fun HabitEntry.formatLoggedAt(): String {
    val loggedOn = loggedAt.atZone(ZoneId.systemDefault()).toLocalDate()

    return if (loggedOn == date) {
        DateUtils.formatDateTime(LocalContext.current, loggedAt.toEpochMilli(), DateUtils.FORMAT_SHOW_TIME)
    } else {
        stringResource(id = R.string.habittrack_habit_detail_logged_on_text, loggedOn.formatShort())
    }
}
