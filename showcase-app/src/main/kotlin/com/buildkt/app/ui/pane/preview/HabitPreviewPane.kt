package com.buildkt.app.ui.pane.preview

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.buildkt.app.R
import com.buildkt.feature.habit.domain.HabitType
import com.buildkt.feature.habit.domain.PredefinedHabit
import com.buildkt.feature.habit.presentation.addhabit.AddHabitUiState
import com.buildkt.feature.habit.presentation.addhabit.AddHabitPane
import com.buildkt.feature.habit.presentation.quickhabits.QuickHabitsPane
import com.buildkt.feature.habit.presentation.quickhabits.QuickHabitsUiState
import com.buildkt.material3.ExtendedMaterialTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun HabitPreviewPane(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier,
) {
    FlowPreview(
        title = stringResource(R.string.habit_preview_title),
        description = stringResource(R.string.habit_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier,
    ) {
        ExtendedMaterialTheme(colorScheme) {
            var contentIndex by remember { mutableIntStateOf(value = 1) }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(2000L)
                    contentIndex = contentIndex % 2 + 1
                }
            }

            AnimatedContent(
                targetState = contentIndex,
                transitionSpec = { fadeIn(animationSpec = tween(durationMillis = 600)) togetherWith fadeOut(animationSpec = tween(durationMillis = 800)) },
            ) { index ->
                when (index) {
                    1 -> QuickHabitsPane(
                        state = QuickHabitsUiState(
                            isLoading = false,
                            habits = listOf(
                                PredefinedHabit("1", "MEDITATE", "Meditate to clear your mind", "lotus", HabitType.POSITIVE),
                                PredefinedHabit("2", "DRINK WATER", "Stay hydrated", "water", HabitType.POSITIVE),
                            ),
                        ),
                        onIntent = {},
                        uiEvents = emptyFlow(),
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets),
                    )
                    2 -> AddHabitPane(
                        state = AddHabitUiState(
                            name = "Stretching",
                            description = "Daily stretch",
                            availableCategories = listOf(
                                com.buildkt.feature.habit.domain.Category("1", "Fitness", "dumbbell"),
                                com.buildkt.feature.habit.domain.Category("2", "Health", "heart"),
                            ),
                        ),
                        onIntent = {},
                        uiEvents = emptyFlow(),
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets),
                    )
                }
            }
        }
    }
}
