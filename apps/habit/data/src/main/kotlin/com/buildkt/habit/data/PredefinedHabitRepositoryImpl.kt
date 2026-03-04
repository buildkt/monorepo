package com.buildkt.habit.data

import com.buildkt.habit.data.local.PredefinedHabitDao
import com.buildkt.habit.data.local.toEntity
import com.buildkt.habit.domain.PredefinedHabits
import com.buildkt.habit.domain.PredefinedHabit
import com.buildkt.habit.domain.repository.PredefinedHabitRepository

class PredefinedHabitRepositoryImpl(
    private val predefinedHabitDao: PredefinedHabitDao,
    private val predefinedHabits: List<PredefinedHabit> = PredefinedHabits,
) : PredefinedHabitRepository {

    override suspend fun getHabits(): List<PredefinedHabit> {
        ensurePredefinedHabitsSeeded()
        return predefinedHabitDao.getAll().map { it.toDomain() }
    }

    override suspend fun getHabit(id: String): PredefinedHabit? {
        ensurePredefinedHabitsSeeded()
        return predefinedHabitDao.getById(id)?.toDomain()
    }

    override suspend fun searchHabits(query: String): List<PredefinedHabit> {
        ensurePredefinedHabitsSeeded()
        return if (query.isBlank()) {
            predefinedHabitDao.getAll().map { it.toDomain() }
        } else {
            predefinedHabitDao.search(query).map { it.toDomain() }
        }
    }

    private suspend fun ensurePredefinedHabitsSeeded() {
        if (predefinedHabitDao.count() == 0) {
            predefinedHabitDao.insertAll(habits = predefinedHabits.map { it.toEntity() })
        }
    }
}
