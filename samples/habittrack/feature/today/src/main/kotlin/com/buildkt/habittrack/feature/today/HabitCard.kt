package com.buildkt.habittrack.feature.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.material3.accessibility.accessibilityHeading
import com.buildkt.material3.accessibility.accessibilityLivePolite
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers

/** One habit: today's total against its goal, and the buttons that log an amount. The rest of the card opens it. */
@Composable
internal fun HabitCard(
    state: HabitUiState,
    onClick: () -> Unit,
    onQuickAdd: (amount: Long) -> Unit,
    onOtherAmountClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val habit = state.habit

    Card(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Column(
            modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(imageVector = habit.icon.imageVector, contentDescription = null) // The name says it
                Text(
                    text = habit.name,
                    modifier = Modifier.weight(weight = 1f).accessibilityHeading(),
                    style = TextStyle.Title,
                    maxLines = 2,
                )
                if (state.isGoalMet) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = stringResource(
                            id = R.string.habittrack_today_goal_met_icon_content_description
                        ),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            Text(
                text = stringResource(
                    id = R.string.habittrack_today_progress_text,
                    habit.formatShort(state.total),
                    habit.format(habit.dailyGoal),
                ),
                // Announces the new total after an amount is logged or undone
                modifier = Modifier.accessibilityLivePolite(),
                maxLines = 2,
            )
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth(),
                trackColor = MaterialTheme.colorScheme.surface,
            )

            FlowRow(horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small)) {
                habit.quickAddAmounts.forEach { amount ->
                    val description = stringResource(
                        id = R.string.habittrack_today_quick_add_button_content_description,
                        habit.format(amount),
                        habit.name,
                    )
                    Button(
                        onClick = { onQuickAdd(amount) },
                        text = stringResource(
                            id = R.string.habittrack_today_quick_add_button_label,
                            habit.formatShort(amount),
                        ),
                        modifier = Modifier.semantics { contentDescription = description },
                    )
                }

                val description = stringResource(
                    id = R.string.habittrack_today_other_amount_button_content_description,
                    habit.name,
                )
                Button(
                    onClick = onOtherAmountClicked,
                    text = stringResource(id = R.string.habittrack_today_other_amount_button_label),
                    modifier = Modifier.semantics { contentDescription = description },
                    style = ButtonStyle.Text,
                )
            }
        }
    }
}

private val HabitIcon.imageVector: ImageVector
    get() = when (this) {
        HabitIcon.WATER -> Icons.Outlined.WaterDrop
        HabitIcon.MEDITATION -> Icons.Outlined.SelfImprovement
        HabitIcon.FRUIT -> Icons.Outlined.Eco
        HabitIcon.OTHER -> Icons.Outlined.TaskAlt
    }
