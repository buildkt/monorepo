package com.buildkt.habittrack.data

import androidx.room.withTransaction
import com.buildkt.coroutines.IoDispatcher
import com.buildkt.habittrack.data.local.DailyTotal
import com.buildkt.habittrack.data.local.HabitGoalEntity
import com.buildkt.habittrack.data.local.HabitTrackDatabase
import com.buildkt.habittrack.data.local.PendingSyncState
import com.buildkt.habittrack.data.local.toEntity
import com.buildkt.habittrack.data.mapper.catchingDataErrors
import com.buildkt.habittrack.data.mapper.runDataCatching
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import java.time.Clock
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class HabitEntryRepositoryImpl @Inject constructor(
    private val database: HabitTrackDatabase,
    private val clock: Clock,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : HabitEntryRepository {

    private val habitDao = database.habitDao()

    private val entryDao = database.habitEntryDao()

    override fun observeEntries(habitId: String, date: LocalDate): Flow<List<HabitEntry>> =
        entryDao.observeByDate(habitId, date)
            .map { entries -> entries.map { it.toDomain() } }
            .distinctUntilChanged()
            .catchingDataErrors()
            .flowOn(ioDispatcher)

    override fun observeDays(habitId: String, from: LocalDate?, to: LocalDate): Flow<List<HabitDay>> =
        combine(entryDao.observeDailyTotals(habitId, from, to), habitDao.observeGoals(habitId)) { totals, goals ->
            val firstDay = from ?: (totals.map { it.date } + goals.map { it.effectiveFrom }).minOrNull() ?: to
            days(from = firstDay, to = to, totals = totals, goals = goals)
        }
            .distinctUntilChanged()
            .catchingDataErrors()
            .flowOn(ioDispatcher)

    override fun observeTotals(date: LocalDate): Flow<Map<String, Long>> = entryDao.observeTotals(date)
        .map { totals -> totals.associate { it.habitId to it.total } }
        .distinctUntilChanged()
        .catchingDataErrors()
        .flowOn(ioDispatcher)

    override suspend fun hasEntries(habitId: String): Boolean = withContext(ioDispatcher) {
        runDataCatching { entryDao.hasEntries(habitId) }
    }

    override suspend fun add(entry: HabitEntry): HabitEntry = write {
        entry.validate()?.let { throw AppErrorException(it) }
        habitDao.getById(entry.habitId) ?: throw notFound()

        val added = entry.copy(id = entry.id.ifBlank { UUID.randomUUID().toString() })
        entryDao.upsert(added.toEntity(clock.millis(), PendingSyncState.PENDING_CREATE))
        added
    }

    override suspend fun update(entry: HabitEntry): Unit = write {
        entry.validate()?.let { throw AppErrorException(it) }

        val saved = entryDao.getById(entry.id) ?: throw notFound()
        entryDao.upsert(entry.toEntity(clock.millis(), saved.pendingSyncState.afterUpdate()))
    }

    override suspend fun delete(id: String): Unit = write {
        entryDao.markDeleted(id, updatedAtMillis = clock.millis())
    }

    private suspend fun <T> write(block: suspend () -> T): T = withContext(ioDispatcher) {
        runDataCatching { database.withTransaction { block() } }
    }

    private fun notFound() = AppErrorException(AppError.Local(AppError.LocalType.NOT_FOUND))
}

/** Every day from [from] to [to], with the goal that applied then. [goals] are sorted, oldest first. */
private fun days(
    from: LocalDate,
    to: LocalDate,
    totals: List<DailyTotal>,
    goals: List<HabitGoalEntity>,
): List<HabitDay> {
    val totalByDate = totals.associate { it.date to it.total }

    return generateSequence(from) { it.plusDays(1) }
        .takeWhile { it <= to }
        .map { date ->
            HabitDay(
                date = date,
                total = totalByDate[date] ?: 0,
                goal = goals.lastOrNull { it.effectiveFrom <= date }?.amount,
            )
        }
        .toList()
}
