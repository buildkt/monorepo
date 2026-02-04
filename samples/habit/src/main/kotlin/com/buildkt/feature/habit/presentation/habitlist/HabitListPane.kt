package com.buildkt.feature.habit.presentation.habitlist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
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
import com.buildkt.feature.habit.domain.Habit
import com.buildkt.feature.habit.domain.StreakFrequency
import com.buildkt.feature.habit.domain.StreakGoal
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text as DSText
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

private val pixelColors = listOf(
    Color(0xFF4CAF50),
    Color(0xFFFF9800),
    Color(0xFF9C27B0),
    Color(0xFF2196F3),
    Color(0xFFFFEB3B),
    Color(0xFFF44336),
    Color(0xFF00BCD4),
    Color(0xFFE91E63),
    Color(0xFF388E3C),
)

@Composable
@MviScreen(
    uiState = HabitListUiState::class,
    intent = HabitListIntent::class,
)
fun HabitListPane(
    state: HabitListUiState,
    onIntent: (HabitListIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(HabitListIntent.PaneLaunched) }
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
                    .fillMaxSize()
                    .padding(horizontal = MaterialTheme.spacers.medium),
            ) {
                HabitPixelHeader(
                    onAddClick = { onIntent(HabitListIntent.AddHabitClicked) },
                )
                if (state.setupProgress != null && !state.setupProgress.dismissed) {
                    SetupBanner(
                        progress = state.setupProgress,
                        onDismiss = { onIntent(HabitListIntent.SetupDismissed) },
                    )
                }
                CategoryFilter(
                    categories = state.categories.ifEmpty { defaultCategories() },
                    selectedId = state.selectedCategoryId,
                    onCategorySelected = { onIntent(HabitListIntent.CategorySelected(it)) },
                )
                if (state.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("Loading...", style = MaterialTheme.typography.bodyMedium)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                        modifier = Modifier.weight(1f),
                    ) {
                        items(state.habits, key = { it.habit.id }) { item ->
                            HabitCard(
                                habitWithCompletions = item,
                                selectedEpochDay = state.selectedEpochDay,
                                onToggleCompletion = { id, day ->
                                    onIntent(HabitListIntent.HabitCompletionToggled(id, day))
                                },
                            )
                        }
                    }
                }
                DatePickerStrip(
                    selectedEpochDay = state.selectedEpochDay,
                    onDateSelected = { onIntent(HabitListIntent.DateSelected(it)) },
                )
                BottomNav(
                    selectedTab = "HABITS",
                    onAnalyticsClick = { onIntent(HabitListIntent.AnalyticsTabClicked) },
                    onSettingsClick = { onIntent(HabitListIntent.SettingsTabClicked) },
                )
            }
        },
    )
}

@Composable
private fun HabitPixelHeader(
    onAddClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.small),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PixelLogo(modifier = Modifier.size(40.dp))
            Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
            Column {
                DSText(
                    text = "HABIT",
                    style = TextStyle.Title,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row {
                    listOf("P" to Color(0xFF4CAF50), "I" to Color(0xFFFF9800), "X" to Color(0xFF9C27B0), "E" to Color(0xFF2196F3), "L" to Color(0xFFFFEB3B)).forEach { (c, color) ->
                        DSText(text = c, style = TextStyle.Title, color = color)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedIconButton(onClick = { }) {
                Icon(Icons.Outlined.Star, contentDescription = "Target")
            }
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Text(
                    text = "PRO",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
            Spacer(modifier = Modifier.width(MaterialTheme.spacers.extraSmall))
            IconButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Add habit")
            }
        }
    }
}

@Composable
private fun PixelLogo(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        pixelColors.chunked(3).forEach { rowColors ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                rowColors.forEach { color ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(color, RoundedCornerShape(1.dp)),
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupBanner(
    progress: com.buildkt.feature.habit.domain.SetupProgress,
    onDismiss: () -> Unit,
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
            Icon(
                Icons.Outlined.FitnessCenter,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
            Column(modifier = Modifier.weight(1f)) {
                DSText(
                    text = "COMPLETE SETUP",
                    style = TextStyle.Body,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                LinearProgressIndicator(
                    progress = { progress.progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                )
                DSText(
                    text = "${progress.completedSteps}/${progress.totalSteps}",
                    style = TextStyle.BodySubtle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onDismiss) {
                Text("✕", style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

private fun defaultCategories(): List<HabitListCategory> = listOf(
    HabitListCategory("health", "HEALTH", "heart"),
    HabitListCategory("nutrition", "NUTRITION", "nutrition"),
    HabitListCategory("mindfulness", "MINDFULNESS", "brain"),
)

@Composable
private fun CategoryFilter(
    categories: List<HabitListCategory>,
    selectedId: String?,
    onCategorySelected: (String?) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.small),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
    ) {
        categories.forEach { cat ->
            val selected = cat.id == selectedId
            Surface(
                modifier = Modifier.clickable { onCategorySelected(cat.id) },
                shape = RoundedCornerShape(20.dp),
                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        when (cat.iconName) {
                            "heart" -> Icons.Outlined.Favorite
                            "leaf" -> Icons.Outlined.Restaurant
                            "brain" -> Icons.Outlined.Psychology
                            else -> Icons.Outlined.Favorite
                        },
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(MaterialTheme.spacers.extraSmall))
                    Text(
                        text = cat.name,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun HabitCard(
    habitWithCompletions: HabitWithCompletions,
    selectedEpochDay: Long,
    onToggleCompletion: (habitId: String, epochDay: Long) -> Unit,
) {
    val habit = habitWithCompletions.habit
    val completed = habitWithCompletions.completedEpochDays.contains(selectedEpochDay)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
    ) {
        Column(
            modifier = Modifier.padding(MaterialTheme.spacers.small),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.Star,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(modifier = Modifier.weight(1f).padding(horizontal = MaterialTheme.spacers.small)) {
                    DSText(
                        text = habit.name,
                        style = TextStyle.Title,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    DSText(
                        text = habit.description,
                        style = TextStyle.BodySubtle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                OutlinedIconButton(
                    onClick = { onToggleCompletion(habit.id, selectedEpochDay) },
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Complete",
                        tint = if (completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(
                modifier = Modifier.padding(top = MaterialTheme.spacers.extraSmall),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Outlined.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "0",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
                Text(
                    text = habit.streakGoal.displaySummary(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                listOf(Icons.Outlined.Favorite, Icons.Outlined.Refresh, Icons.Outlined.Star, Icons.Outlined.Psychology).forEach { icon ->
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            HabitCalendarGrid(
                completedEpochDays = habitWithCompletions.completedEpochDays,
                selectedEpochDay = selectedEpochDay,
                modifier = Modifier.padding(top = MaterialTheme.spacers.small),
            )
        }
    }
}

@Composable
private fun HabitCalendarGrid(
    completedEpochDays: Set<Long>,
    selectedEpochDay: Long,
    modifier: Modifier = Modifier,
) {
    val columns = 12
    val rows = 7
    val startEpochDay = selectedEpochDay - (columns * rows - 1)
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            listOf("M", "T", "W", "T", "F", "S", "S").forEach { day ->
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .padding(1.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        for (row in 0 until rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (col in 0 until columns) {
                    val epochDay = startEpochDay + col * 7 + row
                    val isCompleted = epochDay in completedEpochDays
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .then(
                                if (isCompleted) Modifier.background(Color(0xFF5EC8E6))
                                else Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(1.dp))
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun DatePickerStrip(
    selectedEpochDay: Long,
    onDateSelected: (Long) -> Unit,
) {
    val scrollState = rememberScrollState()
    val todayEpoch = System.currentTimeMillis() / 86_400_000
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(vertical = MaterialTheme.spacers.small),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
    ) {
        (-3..3).forEach { offset ->
            val epochDay = todayEpoch + offset
            val dayOfWeek = when (((epochDay + 4) % 7).toInt()) {
                0 -> "SUN"
                1 -> "MON"
                2 -> "TUE"
                3 -> "WED"
                4 -> "THU"
                5 -> "FRI"
                6 -> "SAT"
                else -> "?"
            }
            val month = when (((epochDay / 31) % 12).toInt()) {
                0 -> "JAN"
                1 -> "FEB"
                2 -> "MAR"
                3 -> "APR"
                4 -> "MAY"
                5 -> "JUN"
                6 -> "JUL"
                7 -> "AUG"
                8 -> "SEP"
                9 -> "OCT"
                10 -> "NOV"
                11 -> "DEC"
                else -> "FEB"
            }
            val dayOfMonth = ((epochDay % 31) + 31) % 31 + 1
            val isSelected = epochDay == selectedEpochDay
            Surface(
                modifier = Modifier.clickable { onDateSelected(epochDay) },
                shape = RoundedCornerShape(8.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = dayOfMonth.toString(),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "$dayOfWeek $month 2026",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        IconButton(onClick = { }) {
            Icon(Icons.Outlined.CalendarMonth, contentDescription = "Calendar")
        }
    }
}

@Composable
private fun BottomNav(
    selectedTab: String,
    onAnalyticsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MaterialTheme.spacers.medium),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        listOf(
            Triple("HABITS", Icons.Outlined.Star, null as (() -> Unit)?),
            Triple("ANALYTICS", Icons.Outlined.Refresh, onAnalyticsClick),
            Triple("SETTINGS", Icons.Outlined.Settings, onSettingsClick),
        ).forEach { (tab, icon, onClick) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            ) {
                Icon(icon, contentDescription = tab)
                Text(
                    text = tab,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (tab == selectedTab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (tab == selectedTab) {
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

@Preview(name = "Habit List")
@Composable
private fun HabitListPanePreview() {
    com.buildkt.material3.ExtendedMaterialTheme {
        val habit = Habit(
            id = "1",
            name = "PIXEL PERFECT STREAK",
            description = "Tap the pixel daily to keep your streak...",
            streakGoal = StreakGoal(com.buildkt.feature.habit.domain.HabitType.POSITIVE, StreakFrequency.DAILY, 1),
            colorHex = "#5EC8E6",
            categoryIds = listOf("health"),
            reminders = emptyList(),
            startedAtMillis = null,
            reminderMessage = null,
            incrementStep = 1,
        )
        val today = System.currentTimeMillis() / 86_400_000
        HabitListPane(
            state = HabitListUiState(
                isLoading = false,
                habits = listOf(
                    HabitWithCompletions(habit, setOf(today, today - 1, today - 30)),
                    HabitWithCompletions(
                        habit.copy(id = "2", name = "STRETCHING", description = "Daily stretch to loosen up."),
                        setOf(today),
                    ),
                ),
                categories = defaultCategories(),
                selectedCategoryId = "health",
                setupProgress = com.buildkt.feature.habit.domain.SetupProgress(2, 4),
                selectedEpochDay = today,
            ),
            onIntent = {},
            uiEvents = emptyFlow<UiEvent>(),
        )
    }
}
