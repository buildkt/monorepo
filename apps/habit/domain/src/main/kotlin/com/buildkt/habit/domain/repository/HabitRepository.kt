package com.buildkt.habit.domain.repository

import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.HabitAnalytics

interface HabitRepository {

    /**
     * Creates a new habit for the user.
     *
     * This function takes a [Habit] object, persists it, and returns the newly created habit,
     * which may include a generated ID or other repository-side modifications.
     *
     * @param habit The habit to be created.
     * @return The created [Habit] instance.
     */
    suspend fun createHabit(habit: Habit): Habit

    /** User's habits, optionally filtered by category id. */
    suspend fun getUserHabits(categoryId: String?): List<Habit>

    /** Completed days for a habit (epoch day values). */
    suspend fun getCompletions(habitId: String): Set<Long>

    /** Set completion for a app on a given day (epoch day). */
    suspend fun setCompletion(habitId: String, epochDay: Long, completed: Boolean)

    /** Toggle completion for a app on a given day. */
    suspend fun toggleCompletion(habitId: String, epochDay: Long)

    /** Analytics for a specific app or for all habits when habitId is null. */
    suspend fun getAnalytics(habitId: String?): HabitAnalytics
}
