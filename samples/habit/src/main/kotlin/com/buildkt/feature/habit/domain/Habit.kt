package com.buildkt.feature.habit.domain

data class Habit(
    val id: String,
    val name: String,
    val description: String,
    val streakGoal: StreakGoal,
    val colorHex: String,
    val categoryIds: List<String>,
    val reminders: List<Reminder>,
    val startedAtMillis: Long?,
    val reminderMessage: String?,
    val incrementStep: Int,
)
