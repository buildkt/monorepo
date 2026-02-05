package com.buildkt.habit.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.StreakFrequency
import com.buildkt.habit.domain.StreakGoal

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val colorHex: String,
    val categoryIds: String,
    val startedAtMillis: Long?,
    val reminderMessage: String?,
    val incrementStep: Int,
    val streakFrequency: String,
    val completionsPerDay: Int,
    val timesPerWeek: Int?,
    val timesPerMonth: Int?,
) {
    fun toDomain(): Habit = Habit(
        id = id,
        name = name,
        description = description,
        streakGoal = StreakGoal(
            frequency = StreakFrequency.valueOf(streakFrequency),
            completionsPerDay = completionsPerDay,
            timesPerWeek = timesPerWeek,
            timesPerMonth = timesPerMonth,
        ),
        colorHex = colorHex,
        categoryIds = if (categoryIds.isBlank()) emptyList() else categoryIds.split(","),
        reminders = emptyList(),
        startedAtMillis = startedAtMillis,
        reminderMessage = reminderMessage,
        incrementStep = incrementStep,
    )
}

fun Habit.toEntity(): HabitEntity = HabitEntity(
    id = id,
    name = name,
    description = description,
    colorHex = colorHex,
    categoryIds = categoryIds.joinToString(","),
    startedAtMillis = startedAtMillis,
    reminderMessage = reminderMessage,
    incrementStep = incrementStep,
    streakFrequency = streakGoal.frequency.name,
    completionsPerDay = streakGoal.completionsPerDay,
    timesPerWeek = streakGoal.timesPerWeek,
    timesPerMonth = streakGoal.timesPerMonth,
)
