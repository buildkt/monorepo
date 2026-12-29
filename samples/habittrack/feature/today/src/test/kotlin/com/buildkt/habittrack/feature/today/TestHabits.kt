package com.buildkt.habittrack.feature.today

import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType

internal val water = Habit(
    id = "water",
    name = "Water",
    icon = HabitIcon.WATER,
    type = HabitType.VOLUME,
    unitLabel = null,
    dailyGoal = 2_000,
    quickAddAmounts = listOf(250, 500),
)

internal val meditation = Habit(
    id = "meditation",
    name = "Meditation",
    icon = HabitIcon.MEDITATION,
    type = HabitType.DURATION,
    unitLabel = null,
    dailyGoal = 600,
    quickAddAmounts = listOf(300, 600),
)
