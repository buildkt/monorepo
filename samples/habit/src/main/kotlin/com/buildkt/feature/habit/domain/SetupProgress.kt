package com.buildkt.feature.habit.domain

/**
 * Represents the user's progress through the initial setup flow.
 * @param completedSteps Number of steps completed (e.g. 2)
 * @param totalSteps Total setup steps (e.g. 4)
 * @param dismissed Whether the user has dismissed the setup banner
 */
data class SetupProgress(
    val completedSteps: Int,
    val totalSteps: Int,
    val dismissed: Boolean = false,
) {
    val progressFraction: Float
        get() = if (totalSteps <= 0) 0f else completedSteps.toFloat() / totalSteps
}
