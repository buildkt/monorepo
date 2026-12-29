package com.buildkt.habittrack.feature.progress

import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle

/** "Mon" */
@Composable
internal fun LocalDate.formatWeekday(): String =
    dayOfWeek.getDisplayName(TextStyle.SHORT_STANDALONE, LocalConfiguration.current.locales[0])

/** "Monday" */
@Composable
internal fun LocalDate.formatWeekdayLong(): String =
    dayOfWeek.getDisplayName(TextStyle.FULL_STANDALONE, LocalConfiguration.current.locales[0])

/** "2" */
@Composable
internal fun LocalDate.formatDayOfMonth(): String =
    NumberFormat.getIntegerInstance(LocalConfiguration.current.locales[0]).format(dayOfMonth)

/** The week's dates, "Mar 2 – 8", with the year when it isn't this one. */
@Composable
internal fun ProgressWeek.formatDates(): String {
    val yearFlag = if (days.first().year == today.year) DateUtils.FORMAT_NO_YEAR else DateUtils.FORMAT_SHOW_YEAR

    return DateUtils.formatDateRange(
        LocalContext.current,
        days.first().noonMillis(),
        days.last().noonMillis(),
        DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH or yearFlag,
    )
}

/** Noon, as midnight doesn't exist on every day in every time zone. */
private fun LocalDate.noonMillis(): Long = atTime(12, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

/** Never rounded up: a goal that was nearly met doesn't read as 100%. */
@Composable
internal fun formatPercent(fraction: Double): String =
    NumberFormat.getPercentInstance(LocalConfiguration.current.locales[0])
        .apply { roundingMode = RoundingMode.DOWN }
        .format(fraction)
