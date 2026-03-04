package com.buildkt.habit.data

import com.buildkt.habit.data.local.CompletionEntity
import com.buildkt.habit.data.local.HabitDao
import com.buildkt.habit.data.local.toEntity
import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.HabitAnalytics
import com.buildkt.habit.domain.repository.HabitRepository
import java.util.UUID

class HabitRepositoryImpl(
    private val habitDao: HabitDao,
) : HabitRepository {

    override suspend fun createHabit(habit: Habit): Habit {
        val withId = habit.copy(id = UUID.randomUUID().toString())
        habitDao.insert(habit = withId.toEntity())

        return withId
    }

    override suspend fun getUserHabits(categoryId: String?): List<Habit> {
        return if (categoryId == null) {
            habitDao.getAll().map { it.toDomain() }
        } else {
            habitDao.getByCategoryId(categoryId).map { it.toDomain() }
        }
    }

    override suspend fun getCompletions(habitId: String): Set<Long> {
        return habitDao.getCompletions(habitId).toSet()
    }

    override suspend fun setCompletion(habitId: String, epochDay: Long, completed: Boolean) {
        if (completed) {
            habitDao.insertCompletion(CompletionEntity(habitId = habitId, epochDay = epochDay))
        } else {
            habitDao.deleteCompletion(habitId = habitId, epochDay = epochDay)
        }
    }

    override suspend fun toggleCompletion(habitId: String, epochDay: Long) {
        val exists = habitDao.hasCompletion(habitId, epochDay)
        if (exists) {
            habitDao.deleteCompletion(habitId, epochDay)
        } else {
            habitDao.insertCompletion(CompletionEntity(habitId = habitId, epochDay = epochDay))
        }
    }

    override suspend fun getAnalytics(habitId: String?): HabitAnalytics {
        val habits = habitDao.getAll().map { it.toDomain() }
        val effectiveHabitId = habitId ?: habits.firstOrNull()?.id
        val habit = habits.find { it.id == effectiveHabitId } ?: habits.first()
        val completedDays = effectiveHabitId?.let { getCompletions(it) } ?: emptySet()
        val todayEpoch = System.currentTimeMillis() / 86_400_000
        val habitAgeDays = 53
        val totalCheckIns = completedDays.size
        val bestStreak = calculateBestStreak(completedDays)
        val activeStreak = calculateActiveStreak(completedDays, todayEpoch)
        val yearlyCompletedEpochDays = completedDays.filter { d -> d in (todayEpoch - 365)..todayEpoch }.toSet()
        val monthlyFrequency = listOf(2, 1, 4, 1, 3, 2, 1, 2, 3, 5, 4, 3)
        val weeklyFrequency = listOf(3, 5, 8, 6, 7, 8, 2)
        val hourlyFrequency = listOf(0, 0, 0, 0, 0, 1, 2, 3, 4, 5, 4, 3, 2, 3, 4, 3, 2, 1, 2, 3, 2, 1, 0, 0)
        return HabitAnalytics(
            habitId = effectiveHabitId,
            habitName = habit.name,
            habitAgeDays = habitAgeDays,
            activeStreak = activeStreak,
            totalCheckIns = totalCheckIns,
            bestStreak = bestStreak,
            healthScorePercent = 52,
            bounceBackScorePercent = 78,
            variabilityScorePercent = 41,
            completionRatePercent = (totalCheckIns * 100) / habitAgeDays,
            yearlyCompletedEpochDays = yearlyCompletedEpochDays,
            monthlyFrequency = monthlyFrequency,
            weeklyFrequency = weeklyFrequency,
            hourlyFrequency = hourlyFrequency,
        )
    }

    private fun calculateBestStreak(completedDays: Set<Long>): Int {
        if (completedDays.isEmpty()) return 0
        val sorted = completedDays.sorted()
        var best = 1
        var current = 1
        for (i in 1 until sorted.size) {
            if (sorted[i] == sorted[i - 1] + 1) {
                current++
                best = maxOf(best, current)
            } else {
                current = 1
            }
        }
        return best
    }

    private fun calculateActiveStreak(completedDays: Set<Long>, todayEpoch: Long): Int {
        if (!completedDays.contains(todayEpoch) && !completedDays.contains(todayEpoch - 1)) {
            return 0
        }
        var streak = 0
        var day = if (completedDays.contains(todayEpoch)) todayEpoch else todayEpoch - 1
        while (completedDays.contains(day)) {
            streak++
            day--
        }
        return streak
    }
}