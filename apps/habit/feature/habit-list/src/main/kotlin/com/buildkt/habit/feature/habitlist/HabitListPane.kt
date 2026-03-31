package com.buildkt.habit.feature.habitlist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.StreakFrequency
import com.buildkt.habit.domain.StreakGoal
import com.buildkt.habit.feature.habitlist.R
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.bootstrap.components.ListItem
import com.buildkt.material3.components.BottomNavigationBar
import com.buildkt.material3.components.NavigationBarItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch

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
        title = stringResource(R.string.habit_list_title),
        onBackClicked = null,
        snackbarHostState = snackbarHostState,
        bottomBar = {
            BottomNavigationBar(
                navigationBarItem1 = {
                    NavigationBarItem(
                        onClick = { },
                        label = stringResource(R.string.tab_habits),
                        icon = Icons.Outlined.Home,
                        selected = true
                    )
                },
                navigationBarItem2 = {
                    NavigationBarItem(
                        onClick = { onIntent(HabitListIntent.AnalyticsTabClicked) },
                        label = stringResource(R.string.tab_analytics),
                        icon = Icons.Outlined.Analytics,
                        selected = false
                    )
                },
                navigationBarItem3 = {
                    NavigationBarItem(
                        onClick = { onIntent(HabitListIntent.SettingsTabClicked) },
                        label = stringResource(R.string.tab_settings),
                        icon = Icons.Outlined.Settings,
                        selected = false
                    )
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { onIntent(HabitListIntent.AddHabitClicked) },
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.habit_list_add_habit_content_description),
                )
                Text(stringResource(R.string.habit_list_add_habit))
            }
        },
        content = {
            Column(
                modifier = Modifier.fillMaxSize(),
            ) {
                DatePickerStrip(
                    selectedEpochDay = state.selectedEpochDay,
                    onDateSelected = { onIntent(HabitListIntent.DateSelected(it)) },
                )

                if (state.isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(stringResource(R.string.habit_list_loading), style = MaterialTheme.typography.bodyMedium)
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
                                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.small),
                            )
                        }
                    }
                }
            }
        },
    )
}

private fun defaultCategories(): List<HabitListCategory> = listOf(
    HabitListCategory("health", "HEALTH", "heart"),
    HabitListCategory("nutrition", "NUTRITION", "nutrition"),
    HabitListCategory("mindfulness", "MINDFULNESS", "brain"),
)

@Composable
private fun HabitCard(
    habitWithCompletions: HabitWithCompletions,
    selectedEpochDay: Long,
    onToggleCompletion: (habitId: String, epochDay: Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val habit = habitWithCompletions.habit
    val completed = habitWithCompletions.completedEpochDays.contains(selectedEpochDay)

    ListItem(
        modifier = modifier,
        // onClick = onClick,
        trailingContent = if (completed) {
            null
        } else {
            {
                IconButton(onClick = { }) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                    )
                }
            }
        },
        firstLine = habit.name,
        secondLine = habit.description,
    )
}

private const val INFINITE_SCROLL_DAYS = 1000
private const val DATE_ITEM_WIDTH_DP = 64
private const val MILLIS_PER_DAY = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerStrip(
    selectedEpochDay: Long,
    onDateSelected: (Long) -> Unit,
) {
    val todayEpoch = remember { System.currentTimeMillis() / MILLIS_PER_DAY }
    val centerIndex = INFINITE_SCROLL_DAYS
    val scope = rememberCoroutineScope()

    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = centerIndex - 3,
    )

    val isNotCenteredOnToday by remember {
        derivedStateOf {
            val firstVisibleIndex = listState.firstVisibleItemIndex
            val visibleCount = listState.layoutInfo.visibleItemsInfo.size
            val centerVisibleIndex = firstVisibleIndex + visibleCount / 2
            kotlin.math.abs(centerVisibleIndex - centerIndex) > 1
        }
    }

    val selectedDayOffset = (selectedEpochDay - todayEpoch).toInt()
    val isSelectedNotToday = selectedDayOffset != 0

    var hasScrolledOnce by remember { mutableStateOf(false) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.isScrollInProgress }
            .collect { isScrolling ->
                if (isScrolling && !hasScrolledOnce) {
                    hasScrolledOnce = true
                }
            }
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        Column {
            LazyRow(
                state = listState,
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = MaterialTheme.spacers.small),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
            ) {
                items(
                    count = INFINITE_SCROLL_DAYS * 2,
                    key = { it }
                ) { index ->
                    val dayOffset = index - centerIndex
                    val epochDay = todayEpoch + dayOffset
                    val isToday = dayOffset == 0

                    DateItem(
                        epochDay = epochDay,
                        isSelected = epochDay == selectedEpochDay,
                        isToday = isToday,
                        onClick = { onDateSelected(epochDay) },
                    )
                }
            }

            AnimatedVisibility(
                visible = hasScrolledOnce && (isNotCenteredOnToday || isSelectedNotToday),
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.spacers.small, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = {
                            onDateSelected(todayEpoch)
                            scope.launch {
                                listState.animateScrollToItem(centerIndex - 3)
                            }
                        },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.weight(1f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Today,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = stringResource(R.string.habit_list_back_to_today),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
                    }

                    FilledTonalIconButton(
                        onClick = { },
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = stringResource(R.string.habit_list_open_calendar),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DateItem(
    epochDay: Long,
    isSelected: Boolean,
    isToday: Boolean,
    onClick: () -> Unit,
) {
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

    val (dayOfMonth, month, year) = epochDayToDate(epochDay)
    val monthName = when (month) {
        1 -> "JAN"
        2 -> "FEB"
        3 -> "MAR"
        4 -> "APR"
        5 -> "MAY"
        6 -> "JUN"
        7 -> "JUL"
        8 -> "AUG"
        9 -> "SEP"
        10 -> "OCT"
        11 -> "NOV"
        12 -> "DEC"
        else -> "???"
    }

    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.secondaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday -> MaterialTheme.colorScheme.onSecondaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier
            .width(DATE_ITEM_WIDTH_DP.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = backgroundColor,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = dayOfWeek,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.7f),
            )
            Text(
                text = dayOfMonth.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = contentColor,
            )
            Text(
                text = monthName,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.7f),
            )
            if (isToday && !isSelected) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
    }
}

private fun epochDayToDate(epochDay: Long): Triple<Int, Int, Int> {
    val z = epochDay + 719468
    val era = (if (z >= 0) z else z - 146096) / 146097
    val doe = (z - era * 146097).toInt()
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365
    val y = yoe + era * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100)
    val mp = (5 * doy + 2) / 153
    val d = doy - (153 * mp + 2) / 5 + 1
    val m = mp + (if (mp < 10) 3 else -9)
    val year = (y + (if (m <= 2) 1 else 0)).toInt()
    return Triple(d, m, year)
}

@Preview(name = "Habit List")
@Composable
private fun HabitListPanePreview() {
    ExtendedMaterialTheme {
        val habit = Habit(
            id = "1",
            name = "Pixel perfect streak",
            description = "Tap the pixel daily to keep your streak...",
            streakGoal = StreakGoal(StreakFrequency.DAILY, 1),
            colorHex = "#5EC8E6",
            categoryIds = listOf("health"),
            reminders = emptyList(),
            startedAtMillis = null,
            reminderMessage = null,
            incrementStep = 1,
        )
        val today = System.currentTimeMillis() / MILLIS_PER_DAY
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
                selectedEpochDay = today,
            ),
            onIntent = {},
            uiEvents = emptyFlow<UiEvent>(),
        )
    }
}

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
