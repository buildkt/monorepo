package com.buildkt.feature.habit.domain

interface HabitRepository {
    fun getPredefinedHabits(type: HabitType?): List<PredefinedHabit>
    fun searchPredefinedHabits(query: String, type: HabitType?): List<PredefinedHabit>
    fun getCategories(): List<Category>
    suspend fun createCategory(name: String, iconName: String): Category
    suspend fun createHabit(habit: Habit): Habit
}
