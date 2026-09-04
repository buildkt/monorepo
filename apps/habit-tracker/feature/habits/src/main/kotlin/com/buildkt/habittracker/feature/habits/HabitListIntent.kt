package com.buildkt.habittracker.feature.habits

sealed interface HabitListIntent {
    data object LoadHabits : HabitListIntent
    data class AddQuickEntry(val habitId: String, val value: Float) : HabitListIntent
    data class SelectHabit(val id: String) : HabitListIntent
    data object AddHabit : HabitListIntent
    data class HabitsLoaded(val habits: List<com.buildkt.habittracker.domain.Habit>) : HabitListIntent
}
