package com.buildkt.habittrack.feature.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import java.time.LocalDate

/** A habit's seven days. TalkBack reads the card as one: its name, the days met, and each day so far. */
@Composable
internal fun HabitWeekCard(week: HabitWeek, today: LocalDate, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Column(
            modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
        ) {
            Text(text = week.habit.name, style = TextStyle.Title, maxLines = 2)
            Text(
                text = pluralStringResource(
                    id = R.plurals.habittrack_progress_days_met_text,
                    week.daysMet,
                    week.daysMet,
                ),
                style = TextStyle.BodySubtle,
                maxLines = 2,
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                week.days.forEach { day ->
                    Box(modifier = Modifier.weight(weight = 1f), contentAlignment = Alignment.Center) {
                        DayMark(day = day, today = today)
                    }
                }
            }
        }
    }
}

/**
 * A check when the goal was met, a ring filled as far as the day got when it wasn't, and only a dot when there's
 * nothing to judge: a day to come, or from before the habit existed. They differ in shape, not just in color.
 */
@Composable
private fun DayMark(day: HabitDay, today: LocalDate, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val goal = day.goal.takeIf { day.date <= today }

    if (goal == null) {
        Box(modifier = modifier.size(size = 32.dp).drawBehind { drawCircle(colors.outline, radius = 2.dp.toPx()) })
        return
    }

    val description = if (day.isGoalMet) {
        stringResource(
            id = R.string.habittrack_progress_day_goal_met_content_description,
            day.date.formatWeekdayLong(),
        )
    } else {
        stringResource(
            id = R.string.habittrack_progress_day_partial_content_description,
            day.date.formatWeekdayLong(),
            formatPercent(day.total.toDouble() / goal),
        )
    }

    Box(
        modifier = modifier
            .size(size = 32.dp)
            .semantics { contentDescription = description }
            .drawBehind {
                if (day.isGoalMet) {
                    drawCircle(color = colors.primary)
                } else {
                    drawRing(fraction = day.total.toFloat() / goal, color = colors.primary, track = colors.outline)
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        if (day.isGoalMet) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null, // The day's description says it
                modifier = Modifier.size(size = 20.dp),
                tint = colors.onPrimary,
            )
        }
    }
}

private fun DrawScope.drawRing(fraction: Float, color: Color, track: Color) {
    val width = 4.dp.toPx()
    val inset = width / 2 // So that the thick line stays inside

    drawCircle(color = track, radius = size.minDimension / 2 - inset, style = Stroke(width = 1.dp.toPx()))
    if (fraction > 0f) {
        drawArc(
            color = color,
            startAngle = -90f,
            sweepAngle = 360 * fraction,
            useCenter = false,
            topLeft = Offset(x = inset, y = inset),
            size = Size(width = size.width - width, height = size.height - width),
            style = Stroke(width = width, cap = StrokeCap.Round),
        )
    }
}
