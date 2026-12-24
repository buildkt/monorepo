package com.buildkt.habittrack.feature.habitdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import java.time.LocalDate

/** Up to this many days, each one has room for its own label. */
private const val MAX_LABELED_DAYS = 7

/**
 * A bar per day, with a line at the goal that day had: a bar that reaches it met the goal, so that isn't told by color
 * alone. Tapping a day selects it.
 */
@Composable
internal fun HistoryChart(
    habit: Habit,
    days: List<HabitDay>,
    today: LocalDate,
    selectedDate: LocalDate?,
    onDaySelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Room above the highest bar or line, so that it isn't cut off
    val highest = days.maxOfOrNull { maxOf(it.total, it.goal ?: 0) } ?: 0
    val scale = highest.coerceAtLeast(1) * 1.05f

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.extraSmall),
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(height = 160.dp).selectableGroup()) {
            days.forEach { day ->
                DayBar(
                    day = day,
                    scale = scale,
                    description = habit.describe(day, today),
                    selected = day.date == selectedDate,
                    onClick = { onDaySelected(day.date) },
                    modifier = Modifier.weight(weight = 1f),
                )
            }
        }
        DateLabels(days = days, today = today)
    }
}

@Composable
private fun DayBar(
    day: HabitDay,
    scale: Float,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val barColor = if (day.isGoalMet) colors.primary else colors.outline
    val goalColor = colors.onSurfaceVariant
    // Faint, or an empty day in a month would look like a bar
    val selectionColor = if (selected) colors.onSurface.copy(alpha = 0.12f) else Color.Transparent

    Box(
        modifier = modifier
            .height(height = 160.dp)
            .clip(shape = MaterialTheme.shapes.extraSmall)
            .background(color = selectionColor)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .semantics { contentDescription = description }
            .drawBehind {
                drawBar(fraction = day.total / scale, color = barColor)
                day.goal?.let { drawGoal(fraction = it / scale, color = goalColor) }
            },
    )
}

/** Rounded at the top only, as it stands on the baseline. */
private fun DrawScope.drawBar(fraction: Float, color: Color) {
    if (fraction <= 0f) return

    val gap = 1.dp.toPx() // On each side, so 2 dp between bars
    val width = (size.width - 2 * gap).coerceAtMost(24.dp.toPx())
    val height = (size.height * fraction).coerceAtLeast(2.dp.toPx()) // Always visible, however little it is
    val bar = Rect(
        offset = Offset(x = (size.width - width) / 2, y = size.height - height),
        size = Size(width = width, height = height),
    )
    val corner = CornerRadius(4.dp.toPx().coerceAtMost(minOf(width / 2, height)))

    drawPath(path = Path().apply { addRoundRect(RoundRect(bar, corner, corner)) }, color = color)
}

/** Across the whole width, so that neighboring days with the same goal make one line. */
private fun DrawScope.drawGoal(fraction: Float, color: Color) {
    val y = size.height * (1 - fraction)
    drawLine(
        color = color,
        start = Offset(x = 0f, y = y),
        end = Offset(x = size.width, y = y),
        strokeWidth = 2.dp.toPx(),
    )
}

/** Every weekday, or only the first and last date when there are too many. TalkBack reads the dates with the bars. */
@Composable
private fun DateLabels(days: List<HabitDay>, today: LocalDate) {
    if (days.isEmpty()) return

    Row(modifier = Modifier.fillMaxWidth().clearAndSetSemantics {}) {
        if (days.size <= MAX_LABELED_DAYS) {
            days.forEach { day ->
                Text(
                    text = day.date.formatWeekday(),
                    modifier = Modifier.weight(weight = 1f),
                    style = TextStyle.Label,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        } else {
            Text(
                text = days.first().date.formatShort(),
                modifier = Modifier.weight(weight = 1f),
                style = TextStyle.Label,
            )
            Text(text = days.last().date.formatDay(today), style = TextStyle.Label)
        }
    }
}

/** "Monday, March 2: 1.25 L of 2 L", and whether the goal was met. */
@Composable
private fun Habit.describe(day: HabitDay, today: LocalDate): String = stringResource(
    id = if (day.isGoalMet) {
        R.string.habittrack_habit_detail_day_goal_met_content_description
    } else {
        R.string.habittrack_habit_detail_day_content_description
    },
    day.date.formatDay(today),
    formatTotal(day),
)
