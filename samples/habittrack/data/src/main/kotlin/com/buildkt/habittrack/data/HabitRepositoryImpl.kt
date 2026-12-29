package com.buildkt.habittrack.data

import androidx.room.withTransaction
import com.buildkt.coroutines.IoDispatcher
import com.buildkt.habittrack.data.local.HabitEntity
import com.buildkt.habittrack.data.local.HabitGoalEntity
import com.buildkt.habittrack.data.local.HabitTrackDatabase
import com.buildkt.habittrack.data.local.HabitWithGoal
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

    override fun observeActive(): Flow<List<Habit>> = habitDao.observeActive().toDomain()

    override fun observeArchived(): Flow<List<Habit>> = habitDao.observeArchived().toDomain()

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

        val saved = habitDao.getById(habit.id) ?: throw notFound()
        if (habit.type != saved.type && entryDao.hasEntries(habit.id)) {
            throw AppErrorException(AppError.ValidationError.TypeLocked)
        }

        habitDao.upsert(habit.toEntity(clock.millis(), saved.pendingSyncState.afterUpdate()))
        setGoal(habitId = habit.id, amount = habit.dailyGoal)
    }

    override suspend fun move(id: String, toIndex: Int): Unit = write {
        val habits = habitDao.getActive().toMutableList()
        val fromIndex = habits.indexOfFirst { it.id == id }
        if (fromIndex < 0) throw notFound()

        val moved = habits.removeAt(fromIndex)
        habits.add(index = toIndex.coerceIn(0, habits.size), element = moved)

        habits.forEachIndexed { index, habit ->
            if (habit.position != index) habitDao.upsert(habit.copy(position = index).updated())
        }
    }

    override suspend fun setArchived(id: String, isArchived: Boolean): Unit = write {
        val habit = habitDao.getById(id) ?: throw notFound()
        if (habit.isArchived == isArchived) return@write

        // The others may have been reordered since it was archived, so its old position means nothing anymore
        val position = if (isArchived) habit.position else habitDao.nextPosition()
        habitDao.upsert(habit.copy(isArchived = isArchived, position = position).updated())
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

    private fun Flow<List<HabitWithGoal>>.toDomain(): Flow<List<Habit>> = this
        .map { habits -> habits.map { it.toDomain() } }
        .distinctUntilChanged()
        .catchingDataErrors()
        .flowOn(ioDispatcher)

    /** Marks a changed row as changed now, and still to sync. */
    private fun HabitEntity.updated(): HabitEntity =
        copy(updatedAtMillis = clock.millis(), pendingSyncState = pendingSyncState.afterUpdate())

    private fun notFound() = AppErrorException(AppError.Local(AppError.LocalType.NOT_FOUND))

    /** Runs [block] in one transaction, so a habit is never saved without its goal. */
    private suspend fun <T> write(block: suspend () -> T): T = withContext(ioDispatcher) {
        runDataCatching { database.withTransaction { block() } }
    }
}
