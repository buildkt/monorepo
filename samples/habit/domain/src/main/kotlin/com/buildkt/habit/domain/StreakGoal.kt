package com.buildkt.habit.domain

data class StreakGoal(
    val frequency: StreakFrequency,
    val completionsPerDay: Int,
    val timesPerWeek: Int? = null,
    val timesPerMonth: Int? = null,
) {
    fun displaySummary(): String = when (frequency) {
        StreakFrequency.DAILY -> "$completionsPerDay x daily"
        StreakFrequency.WEEKLY -> "${timesPerWeek ?: 1} x weekly"
        StreakFrequency.MONTHLY -> "${timesPerMonth ?: 1} x monthly"
    }
}

enum class StreakFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
}
