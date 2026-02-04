package com.buildkt.feature.habit.presentation.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Assessment
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.max
import com.buildkt.feature.habit.domain.HabitAnalytics
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text as DSText
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private val accentBlue = Color(0xFF5EC8E6)
private val chartMaxBarHeight = 80.dp

@Composable
@MviScreen(
    uiState = AnalyticsUiState::class,
    intent = AnalyticsIntent::class,
)
fun AnalyticsPane(
    state: AnalyticsUiState,
    onIntent: (AnalyticsIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(AnalyticsIntent.PaneLaunched) }
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "",
        onBackClicked = null,
        snackbarHostState = snackbarHostState,
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MaterialTheme.spacers.medium)
                    .verticalScroll(rememberScrollState()),
            ) {
                AnalyticsHeader(
                    selectedHabitName = state.analytics?.habitName,
                    onHabitDropdownClick = { },
                    onPrevClick = { },
                    onNextClick = { },
                )
                if (state.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Loading...", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    state.analytics?.let { analytics ->
                        UnlockAnalyticsCard()
                        HabitAnalyticsCard(
                            habitName = analytics.habitName,
                            habitDescription = "Tap the pixel daily to keep your stre...",
                            onShareClick = { },
                        )
                        YearlyActivityGrid(completedEpochDays = analytics.yearlyCompletedEpochDays)
                        MetricCards(
                            habitAgeDays = analytics.habitAgeDays,
                            activeStreak = analytics.activeStreak,
                            totalCheckIns = analytics.totalCheckIns,
                            bestStreak = analytics.bestStreak,
                        )
                        ScoreProgressSectionFixed(
                            healthScore = analytics.healthScorePercent,
                            bounceBackScore = analytics.bounceBackScorePercent,
                            variabilityScore = analytics.variabilityScorePercent,
                            completionRate = analytics.completionRatePercent,
                        )
                        BarChartSection(
                            title = "MONTHLY FREQUENCY",
                            labels = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"),
                            values = analytics.monthlyFrequency,
                        )
                        BarChartSection(
                            title = "WEEKLY FREQUENCY",
                            labels = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"),
                            values = analytics.weeklyFrequency,
                        )
                        BarChartSection(
                            title = "HOURLY FREQUENCY",
                            labels = listOf("12AM", "5AM", "10AM", "3PM", "8PM"),
                            values = analytics.hourlyFrequency,
                            isHourly = true,
                        )
                    }
                }
                AnalyticsBottomNav(
                    onHabitsClick = { onIntent(AnalyticsIntent.HabitsTabClicked) },
                    onSettingsClick = { onIntent(AnalyticsIntent.SettingsTabClicked) },
                )
            }
        },
    )
}

@Composable
private fun AnalyticsHeader(
    selectedHabitName: String?,
    onHabitDropdownClick: () -> Unit,
    onPrevClick: () -> Unit,
    onNextClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        DSText(
            text = "ANALYTICS",
            style = TextStyle.Title,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { }) {
                Icon(Icons.Outlined.Description, contentDescription = "Report")
            }
            Surface(
                modifier = Modifier.clickable(onClick = onHabitDropdownClick),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(MaterialTheme.spacers.extraSmall))
                    Text(
                        text = selectedHabitName ?: "Select habit",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                    Icon(Icons.Outlined.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            IconButton(onClick = onPrevClick) {
                Icon(Icons.Outlined.KeyboardArrowLeft, contentDescription = "Previous")
            }
            IconButton(onClick = onNextClick) {
                Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = "Next")
            }
        }
    }
}

@Composable
private fun UnlockAnalyticsCard() {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.small),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacers.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.size(40.dp),
                //verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                listOf(
                    Color(0xFF4CAF50),
                    Color(0xFF2196F3),
                    Color(0xFFFFEB3B),
                    Color(0xFFF44336),
                ).chunked(2).forEach { rowColors ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        rowColors.forEach { c ->
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .background(c, RoundedCornerShape(2.dp)),
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
            Column(modifier = Modifier.weight(1f)) {
                DSText(
                    text = "UNLOCK ANALYTICS",
                    style = TextStyle.Body,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                DSText(
                    text = "GET PRO TO DISABLE RANDOM ANALYTICS",
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Icon(Icons.Outlined.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun HabitAnalyticsCard(
    habitName: String,
    habitDescription: String,
    onShareClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.small),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.spacers.small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Outlined.Star, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
            Column(modifier = Modifier.weight(1f)) {
                DSText(text = habitName, style = TextStyle.Body, color = MaterialTheme.colorScheme.onSurface)
                DSText(
                    text = habitDescription,
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onShareClick) {
                Icon(Icons.Outlined.Share, contentDescription = "Share")
            }
        }
    }
}

@Composable
private fun YearlyActivityGrid(completedEpochDays: Set<Long>) {
    val todayEpoch = System.currentTimeMillis() / 86_400_000
    val columns = 12
    val rows = 7
    val startEpochDay = todayEpoch - (columns * 7 - 1)
    val monthLabels = listOf("JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.small),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    monthLabels.forEach { month ->
                        Text(
                            text = month,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.extraSmall))
                for (row in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        for (col in 0 until columns) {
                            val epochDay = startEpochDay + col * 7 + row
                            val isCompleted = epochDay in completedEpochDays
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .padding(1.dp)
                                    .clip(RoundedCornerShape(1.dp))
                                    .then(
                                        if (isCompleted) Modifier.background(accentBlue)
                                        else Modifier.background(MaterialTheme.colorScheme.surfaceVariant)
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class MetricItem(val value: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
private fun MetricCards(
    habitAgeDays: Int,
    activeStreak: Int,
    totalCheckIns: Int,
    bestStreak: Int,
) {
    val items = listOf(
        MetricItem(habitAgeDays.toString(), "HABIT AGE (DAYS)", Icons.Outlined.CalendarMonth),
        MetricItem(String.format("%03d", activeStreak), "ACTIVE STREAK (DAYS)", Icons.Outlined.TrendingUp),
        MetricItem(String.format("%03d", totalCheckIns), "TOTAL CHECK-INS", Icons.Outlined.Check),
        MetricItem(bestStreak.toString(), "BEST STREAK (DAYS)", Icons.Outlined.Star),
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.small),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
    ) {
        items.chunked(2).forEach { rowItems ->
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
            ) {
                rowItems.forEach { item ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Box(modifier = Modifier.padding(MaterialTheme.spacers.small)) {
                            Icon(
                                item.icon,
                                contentDescription = null,
                                modifier = Modifier.align(Alignment.TopEnd),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Column {
                                Text(
                                    text = item.value,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = accentBlue,
                                )
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class ScoreItem(val title: String, val percent: Int, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
private fun ScoreProgressSectionFixed(
    healthScore: Int,
    bounceBackScore: Int,
    variabilityScore: Int,
    completionRate: Int,
) {
    val scores = listOf(
        ScoreItem("HEALTH SCORE (%)", healthScore, Icons.Outlined.Assessment),
        ScoreItem("BOUNCE-BACK SCORE (%)", bounceBackScore, Icons.Outlined.Refresh),
        ScoreItem("VARIABILITY SCORE (%)", variabilityScore, Icons.Outlined.TrendingUp),
        ScoreItem("COMPLETION RATE (%)", completionRate, Icons.Outlined.Star),
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
    ) {
        scores.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(item.icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.width(MaterialTheme.spacers.extraSmall))
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${item.percent}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            LinearProgressIndicator(
                progress = { item.percent / 100f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = accentBlue,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        }
    }
}

@Composable
private fun BarChartSection(
    title: String,
    labels: List<String>,
    values: List<Int>,
    isHourly: Boolean = false,
) {
    val maxValue = values.maxOrNull()?.coerceAtLeast(1) ?: 1
    val displayValues = if (isHourly) {
        val step = (values.size / 5).coerceAtLeast(1)
        (0 until 5).map { values.getOrNull(it * step) ?: 0 }
    } else {
        values
    }
    val displayLabels = if (isHourly) labels else labels
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.medium),
    ) {
        DSText(
            text = title,
            style = TextStyle.Body,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = MaterialTheme.spacers.small),
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartMaxBarHeight + 24.dp)
                    .padding(MaterialTheme.spacers.small),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                displayValues.forEachIndexed { i, v ->
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .width(20.dp)
                                .height(
                                    max(4f, chartMaxBarHeight.value * (v.toFloat() / maxValue)).dp
                                )
                                .clip(RoundedCornerShape(2.dp))
                                .background(accentBlue),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = displayLabels.getOrElse(i) { "" },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AnalyticsBottomNav(
    onHabitsClick: () -> Unit,
    onSettingsClick: () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.medium),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        listOf(
            Triple("HABITS", Icons.Outlined.Star, onHabitsClick),
            Triple("ANALYTICS", Icons.Outlined.Refresh, null as (() -> Unit)?),
            Triple("SETTINGS", Icons.Outlined.Settings, onSettingsClick),
        ).forEach { (tab, icon, onClick) ->
            val isAnalytics = tab == "ANALYTICS"
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            ) {
                Icon(
                    icon,
                    contentDescription = tab,
                    tint = if (isAnalytics) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = tab,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isAnalytics) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (isAnalytics) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(2.dp)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}

@Preview(name = "Analytics")
@Composable
private fun AnalyticsPanePreview() {
    com.buildkt.material3.ExtendedMaterialTheme {
        val today = System.currentTimeMillis() / 86_400_000
        val analytics = HabitAnalytics(
            habitId = "1",
            habitName = "PIXEL PERFECT STREAK",
            habitAgeDays = 53,
            activeStreak = 0,
            totalCheckIns = 9,
            bestStreak = 2,
            healthScorePercent = 52,
            bounceBackScorePercent = 78,
            variabilityScorePercent = 41,
            completionRatePercent = 8,
            yearlyCompletedEpochDays = setOf(today, today - 1, today - 30, today - 45),
            monthlyFrequency = listOf(2, 1, 4, 1, 3, 2, 1, 2, 3, 5, 4, 3),
            weeklyFrequency = listOf(3, 5, 8, 6, 7, 8, 2),
            hourlyFrequency = listOf(0, 0, 0, 0, 0, 1, 2, 3, 4, 5, 4, 3, 2, 3, 4, 3, 2, 1, 2, 3, 2, 1, 0, 0),
        )
        AnalyticsPane(
            state = AnalyticsUiState(isLoading = false, analytics = analytics, habits = emptyList()),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
