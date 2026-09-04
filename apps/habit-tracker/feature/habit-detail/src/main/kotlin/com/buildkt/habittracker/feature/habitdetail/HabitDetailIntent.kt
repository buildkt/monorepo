package com.buildkt.habittracker.feature.habitdetail

import com.buildkt.habittracker.domain.Habit
import kotlinx.datetime.LocalDate

sealed interface HabitDetailIntent {
    data class LoadHabitDetail(val id: String) : HabitDetailIntent
    data class HabitDetailLoaded(val habit: Habit, val dailyTotals: List<Pair<LocalDate, Float>>, val average: Float) : HabitDetailIntent
}
