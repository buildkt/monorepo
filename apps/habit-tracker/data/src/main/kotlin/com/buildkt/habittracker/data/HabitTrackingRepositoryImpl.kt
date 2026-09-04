package com.buildkt.habittracker.data

import com.buildkt.habittracker.data.local.dao.HabitEntryDao
import com.buildkt.habittracker.data.local.entity.HabitEntryEntity
import com.buildkt.habittracker.domain.repository.HabitTrackingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

import com.buildkt.habittracker.data.mapper.runDataCatching

@Singleton
class HabitTrackingRepositoryImpl @Inject constructor(
    private val habitEntryDao: HabitEntryDao
) : HabitTrackingRepository {

    override fun observeDailyTotals(habitId: String, days: Int): Flow<List<Pair<LocalDate, Float>>> =
        habitEntryDao.observeDailyTotals(habitId, days).map { totals ->
            totals.map {
                Instant.fromEpochMilliseconds(it.timestamp)
                    .toLocalDateTime(TimeZone.currentSystemDefault()).date to it.total
            }
        }

    override suspend fun addEntry(habitId: String, value: Float) = runDataCatching {
        val entry = HabitEntryEntity(
            id = UUID.randomUUID().toString(),
            habitId = habitId,
            value = value,
            timestamp = System.currentTimeMillis(),
            isSynced = false
        )
        habitEntryDao.insertEntry(entry)
    }

    override fun getDailyAverage(habitId: String): Flow<Float> =
        habitEntryDao.observeDailyAverage(habitId)
}
