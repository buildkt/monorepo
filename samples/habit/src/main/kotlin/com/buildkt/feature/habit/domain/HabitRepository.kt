package com.buildkt.feature.habit.domain

interface HabitRepository {
    fun getPredefinedHabits(type: HabitType?): List<PredefinedHabit>
    fun searchPredefinedHabits(query: String, type: HabitType?): List<PredefinedHabit>
    fun getCategories(): List<Category>
    suspend fun createCategory(name: String, iconName: String): Category
    suspend fun createHabit(habit: Habit): Habit

    /** User's habits, optionally filtered by category id. */
    fun getUserHabits(categoryId: String?): List<Habit>

    /** Completed days for a habit (epoch day values). */
    fun getCompletions(habitId: String): Set<Long>

    /** Set completion for a habit on a given day (epoch day). */
    suspend fun setCompletion(habitId: String, epochDay: Long, completed: Boolean)

    /** Toggle completion for a habit on a given day. */
    suspend fun toggleCompletion(habitId: String, epochDay: Long)

    /** Setup progress for the "Complete Setup" banner. */
    fun getSetupProgress(): SetupProgress

    /** Dismiss the setup banner. */
    suspend fun dismissSetup()

    /** Analytics for a specific habit or for all habits when habitId is null. */
    suspend fun getAnalytics(habitId: String?): HabitAnalytics
}
