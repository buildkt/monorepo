package com.buildkt.feature.habit.domain

/**
 * Analytics data for a habit or aggregate.
 * @param habitId Selected habit id, or null for aggregate
 * @param habitName Display name for the selected habit
 * @param habitAgeDays Days since habit was started
 * @param activeStreak Current streak in days
 * @param totalCheckIns Total number of completions
 * @param bestStreak Longest streak in days
 * @param healthScorePercent 0-100
 * @param bounceBackScorePercent 0-100
 * @param variabilityScorePercent 0-100
 * @param completionRatePercent 0-100
 * @param yearlyCompletedEpochDays Epoch days completed in the displayed year (for grid)
 * @param monthlyFrequency Completions per month (12 values, Jan-Dec)
 * @param weeklyFrequency Completions per weekday (7 values, Mon-Sun)
 * @param hourlyFrequency Completions per hour (24 values, 0-23)
 */
data class HabitAnalytics(
    val habitId: String?,
    val habitName: String,
    val habitAgeDays: Int,
    val activeStreak: Int,
    val totalCheckIns: Int,
    val bestStreak: Int,
    val healthScorePercent: Int,
    val bounceBackScorePercent: Int,
    val variabilityScorePercent: Int,
    val completionRatePercent: Int,
    val yearlyCompletedEpochDays: Set<Long>,
    val monthlyFrequency: List<Int>,
    val weeklyFrequency: List<Int>,
    val hourlyFrequency: List<Int>,
)
