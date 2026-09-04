package com.buildkt.habittracker.data

import com.buildkt.habittracker.data.local.dao.HabitDao
import com.buildkt.habittracker.data.mapper.toDomain
import com.buildkt.habittracker.data.mapper.toEntity
import com.buildkt.habittracker.domain.Habit
import com.buildkt.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

import com.buildkt.habittracker.data.mapper.runDataCatching

import kotlinx.coroutines.flow.first

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao
) : HabitRepository {

    override fun observeHabits(): Flow<List<Habit>> =
        habitDao.observeHabits().map { entities -> entities.map { it.toDomain() } }

    override suspend fun saveHabit(habit: Habit) = runDataCatching {
        habitDao.insertHabit(habit.toEntity())
    }

    override suspend fun deleteHabit(id: String) = runDataCatching {
        habitDao.deleteHabit(id)
    }

    override suspend fun getHabit(id: String): Habit? =
        habitDao.getHabit(id)?.toDomain()

    override suspend fun ensurePresets() = runDataCatching {
        val habits = habitDao.observeHabits().first()
        if (habits.isEmpty()) {
            val presets = listOf(
                Habit("water", "Water", "liters", "#3498db", true),
                Habit("stretch", "Stretching", "times", "#2ecc71", true),
                Habit("steps", "Steps", "steps", "#e67e22", true)
            )
            presets.forEach { habitDao.insertHabit(it.toEntity()) }
        }
    }
}
