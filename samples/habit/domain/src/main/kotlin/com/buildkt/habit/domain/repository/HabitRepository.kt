package com.buildkt.habit.domain.repository

import com.buildkt.habit.domain.Category
import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.HabitAnalytics
import com.buildkt.habit.domain.HabitType
import com.buildkt.habit.domain.PredefinedHabit
import com.buildkt.habit.domain.SetupProgress

interface HabitRepository {
    fun getPredefinedHabits(type: HabitType?): List<PredefinedHabit>
    fun searchPredefinedHabits(query: String, type: HabitType?): List<PredefinedHabit>
    fun getCategories(): List<Category>
    suspend fun createCategory(name: String, iconName: String): Category
    suspend fun createHabit(habit: Habit): Habit

    /** User's habits, optionally filtered by category id. */
    fun getUserHabits(categoryId: String?): List<Habit>

    /** Completed days for a app (epoch day values). */
    fun getCompletions(habitId: String): Set<Long>

    /** Set completion for a app on a given day (epoch day). */
    suspend fun setCompletion(habitId: String, epochDay: Long, completed: Boolean)

    /** Toggle completion for a app on a given day. */
    suspend fun toggleCompletion(habitId: String, epochDay: Long)

    /** Setup progress for the "Complete Setup" banner. */
    fun getSetupProgress(): SetupProgress

    /** Dismiss the setup banner. */
    suspend fun dismissSetup()

    /** Analytics for a specific app or for all habits when habitId is null. */
    suspend fun getAnalytics(habitId: String?): HabitAnalytics
}