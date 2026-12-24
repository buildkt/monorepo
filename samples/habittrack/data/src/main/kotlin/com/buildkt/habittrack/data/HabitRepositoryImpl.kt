package com.buildkt.habittrack.data

import androidx.room.withTransaction
import com.buildkt.coroutines.IoDispatcher
import com.buildkt.habittrack.data.local.HabitGoalEntity
import com.buildkt.habittrack.data.local.HabitTrackDatabase
import com.buildkt.habittrack.data.local.PendingSyncState
import com.buildkt.habittrack.data.local.toEntity
import com.buildkt.habittrack.data.mapper.catchingDataErrors
import com.buildkt.habittrack.data.mapper.runDataCatching
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.repository.HabitRepository
import java.time.Clock
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class HabitRepositoryImpl @Inject constructor(
    private val database: HabitTrackDatabase,
    private val clock: Clock,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : HabitRepository {

    private val habitDao = database.habitDao()

    private val entryDao = database.habitEntryDao()

    override fun observeActive(): Flow<List<Habit>> = habitDao.observeActive()
        .map { habits -> habits.map { it.toDomain() } }
        .distinctUntilChanged()
        .catchingDataErrors()
        .flowOn(ioDispatcher)

    override fun observeById(id: String): Flow<Habit?> = habitDao.observeById(id)
        .map { it?.toDomain() }
        .distinctUntilChanged()
        .catchingDataErrors()
        .flowOn(ioDispatcher)

    override suspend fun create(habit: Habit): Habit = write {
        habit.validate()?.let { throw AppErrorException(it) }

        val created = habit.copy(
            id = habit.id.ifBlank { UUID.randomUUID().toString() },
            position = habitDao.nextPosition(),
        )
        habitDao.upsert(created.toEntity(clock.millis(), PendingSyncState.PENDING_CREATE))
        setGoal(habitId = created.id, amount = created.dailyGoal)
        created
    }

    override suspend fun update(habit: Habit): Unit = write {
        habit.validate()?.let { throw AppErrorException(it) }

        val saved = habitDao.getById(habit.id) ?: throw AppErrorException(AppError.Local(AppError.LocalType.NOT_FOUND))
        if (habit.type != saved.type && entryDao.hasEntries(habit.id)) {
            throw AppErrorException(AppError.ValidationError.TypeLocked)
        }

        habitDao.upsert(habit.toEntity(clock.millis(), saved.pendingSyncState.afterUpdate()))
        setGoal(habitId = habit.id, amount = habit.dailyGoal)
    }

    override suspend fun delete(id: String): Unit = write {
        val now = clock.millis()

        habitDao.markDeleted(id, updatedAtMillis = now)
        habitDao.markGoalsDeleted(habitId = id, updatedAtMillis = now)
        entryDao.markAllDeleted(habitId = id, updatedAtMillis = now)
    }

    /**
     * Makes [amount] the goal from today on, keeping the earlier goals for the days they applied to. A second change
     * on the same day replaces the first.
     */
    private suspend fun setGoal(habitId: String, amount: Long) {
        val current = habitDao.getCurrentGoal(habitId)
        if (current?.amount == amount) return

        val today = LocalDate.now(clock)
        val goal = if (current != null && current.effectiveFrom >= today) {
            // Set today, or "tomorrow" when the user has since travelled west: still the goal to replace
            current.copy(
                amount = amount,
                updatedAtMillis = clock.millis(),
                pendingSyncState = current.pendingSyncState.afterUpdate(),
            )
        } else {
            HabitGoalEntity(
                id = UUID.randomUUID().toString(),
                habitId = habitId,
                amount = amount,
                effectiveFrom = today,
                updatedAtMillis = clock.millis(),
                pendingSyncState = PendingSyncState.PENDING_CREATE,
            )
        }
        habitDao.upsertGoal(goal)
    }

    /** Runs [block] in one transaction, so a habit is never saved without its goal. */
    private suspend fun <T> write(block: suspend () -> T): T = withContext(ioDispatcher) {
        runDataCatching { database.withTransaction { block() } }
    }
}
