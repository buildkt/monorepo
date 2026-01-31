package com.buildkt.feature.habit.domain

data class StreakGoal(
    val habitType: HabitType,
    val frequency: StreakFrequency,
    val completionsPerDay: Int,
    val timesPerWeek: Int? = null,
    val timesPerMonth: Int? = null,
) {
    fun displaySummary(): String = when (frequency) {
        StreakFrequency.DAILY -> "$completionsPerDay X DAILY"
        StreakFrequency.WEEKLY -> "${timesPerWeek ?: 1} X WEEKLY"
        StreakFrequency.MONTHLY -> "${timesPerMonth ?: 1} X MONTHLY"
    }
}

enum class HabitType {
    POSITIVE,
    NEGATIVE,
}

enum class StreakFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
}
