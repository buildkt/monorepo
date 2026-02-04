package com.buildkt.habit.domain

data class PredefinedHabit(
    val id: String,
    val name: String,
    val description: String,
    val iconName: String,
    val type: HabitType,
)
