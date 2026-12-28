package com.buildkt.habittrack.data

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.buildkt.habittrack.data.local.HabitTrackDatabase
import com.buildkt.habittrack.data.local.PendingSyncState
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import java.time.LocalDate
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Both repositories on a real, in-memory database: the rules they share span their tables. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36]) // The newest SDK Robolectric 4.16 emulates
class HabitRepositoriesTest {

    private val monday = LocalDate.of(2026, 3, 2)

    private val clock = TestClock(today = monday)

    private val dispatcher = StandardTestDispatcher()

    private val database = Room
        .inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            HabitTrackDatabase::class.java,
        )
        .allowMainThreadQueries()
        .build()

    private val habits = HabitRepositoryImpl(database, clock, dispatcher)

    private val entries = HabitEntryRepositoryImpl(database, clock, dispatcher)

    @After
    fun tearDown() = database.close()

    private fun habit(name: String = "Reading", goal: Long = 1_000) = Habit(
        id = "",
        name = name,
        icon = HabitIcon.OTHER,
        type = HabitType.NUMBER,
        unitLabel = "pages",
        dailyGoal = goal,
        quickAddAmounts = listOf(100, 500),
    )

    private suspend fun log(habit: Habit, amount: Long, date: LocalDate = clock.today): HabitEntry =
        entries.add(HabitEntry(id = "", habitId = habit.id, amount = amount, date = date, loggedAt = clock.instant()))

    // Habits

    @Test
    fun `a created habit gets an ID and is read back the same`() = runTest(dispatcher) {
        val created = habits.create(habit())

        assertTrue(created.id.isNotBlank())
        assertEquals(created, habits.observeById(created.id).first())
    }

    @Test
    fun `habits are listed in the order they were added, without the archived ones`() = runTest(dispatcher) {
        val reading = habits.create(habit(name = "Reading"))
        val archived = habits.create(habit(name = "Old"))
        val coffee = habits.create(habit(name = "Coffee"))
        habits.update(archived.copy(isArchived = true))

        assertEquals(listOf(reading, coffee), habits.observeActive().first())
        assertEquals(true, habits.observeById(archived.id).first()?.isArchived)
    }

    @Test
    fun `a moved habit takes its new place, and only the rows that changed are to sync`() = runTest(dispatcher) {
        val created = listOf("A", "B", "C", "D").map { habits.create(habit(name = it)) }
        database.openHelper.writableDatabase.execSQL("UPDATE habits SET pendingSyncState = 'SYNCED'")

        habits.move(created[2].id, toIndex = 0)
        assertEquals(listOf("C", "A", "B", "D"), activeNames())
        assertEquals(
            listOf(PendingSyncState.PENDING_UPDATE, PendingSyncState.SYNCED),
            listOf(created[0], created[3]).map { database.habitDao().getById(it.id)?.pendingSyncState },
        )

        habits.move(created[2].id, toIndex = 2)
        assertEquals(listOf("A", "B", "C", "D"), activeNames())

        // The list may have become shorter while the user was dragging
        habits.move(created[0].id, toIndex = 9)
        assertEquals(listOf("B", "C", "D", "A"), activeNames())

        val error = assertFailsWith<AppErrorException> { habits.move("unknown", toIndex = 0) }.error
        assertEquals(AppError.Local(AppError.LocalType.NOT_FOUND), error)
    }

    @Test
    fun `an archived habit keeps its history and goal, and comes back at the end of the list`() = runTest(dispatcher) {
        val created = listOf("b", "A", "C").map { habits.create(habit(name = it)) }
        log(created[0], amount = 100)

        habits.setArchived(created[0].id, isArchived = true)
        habits.setArchived(created[1].id, isArchived = true)
        assertEquals(listOf("C"), activeNames())
        assertEquals(listOf("A", "b"), habits.observeArchived().first().map { it.name })

        habits.setArchived(created[0].id, isArchived = false)
        assertEquals(listOf("C", "b"), activeNames())
        assertEquals(listOf("A"), habits.observeArchived().first().map { it.name })
        assertEquals(
            listOf(HabitDay(monday, total = 100, goal = 1_000)),
            entries.observeDays(created[0].id, from = monday, to = monday).first(),
        )
    }

    private suspend fun activeNames(): List<String> = habits.observeActive().first().map { it.name }

    @Test
    fun `an invalid habit is rejected and nothing is saved`() = runTest(dispatcher) {
        val error = assertFailsWith<AppErrorException> { habits.create(habit(goal = 0)) }.error

        assertEquals(AppError.ValidationError.GoalNotPositive, error)
        assertEquals(emptyList(), habits.observeActive().first())
    }

    @Test
    fun `updating a habit that doesn't exist fails`() = runTest(dispatcher) {
        val error = assertFailsWith<AppErrorException> { habits.update(habit().copy(id = "unknown")) }.error

        assertEquals(AppError.Local(AppError.LocalType.NOT_FOUND), error)
    }

    @Test
    fun `the type can change until the habit has entries`() = runTest(dispatcher) {
        val reading = habits.create(habit())
        habits.update(reading.copy(type = HabitType.DURATION))
        assertEquals(HabitType.DURATION, habits.observeById(reading.id).first()?.type)

        val entry = log(reading, amount = 60)
        val error = assertFailsWith<AppErrorException> { habits.update(reading) }.error
        assertEquals(AppError.ValidationError.TypeLocked, error)

        entries.delete(entry.id)
        habits.update(reading)
        assertEquals(HabitType.NUMBER, habits.observeById(reading.id).first()?.type)
    }

    @Test
    fun `deleting a habit removes its history and keeps the rows to sync`() = runTest(dispatcher) {
        val reading = habits.create(habit(name = "Reading"))
        val coffee = habits.create(habit(name = "Coffee"))
        log(reading, amount = 100)
        log(coffee, amount = 200)

        habits.delete(reading.id)

        assertNull(habits.observeById(reading.id).first())
        assertEquals(listOf(coffee), habits.observeActive().first())
        assertEquals(mapOf(coffee.id to 200L), entries.observeTotals(monday).first())
        listOf("habits", "habit_goals", "habit_entries").forEach { table ->
            val pendingDeletes = database
                .query("SELECT COUNT(*) FROM $table WHERE isDeleted = 1 AND pendingSyncState = 'PENDING_DELETE'", null)
                .use { cursor ->
                    cursor.moveToFirst()
                    cursor.getInt(0)
                }
            assertEquals(1, pendingDeletes, "Rows waiting to be deleted in $table")
        }
    }

    // Goals

    @Test
    fun `a new goal applies from today on and leaves past days as they were`() = runTest(dispatcher) {
        val reading = habits.create(habit(goal = 1_000))
        log(reading, amount = 1_000)

        clock.today = monday.plusDays(2)
        habits.update(reading.copy(dailyGoal = 3_000))

        assertEquals(3_000, habits.observeById(reading.id).first()?.dailyGoal)
        assertEquals(
            listOf(
                HabitDay(date = monday.minusDays(1), total = 0, goal = null),
                HabitDay(date = monday, total = 1_000, goal = 1_000),
                HabitDay(date = monday.plusDays(1), total = 0, goal = 1_000),
                HabitDay(date = monday.plusDays(2), total = 0, goal = 3_000),
            ),
            entries.observeDays(reading.id, from = monday.minusDays(1), to = monday.plusDays(2)).first(),
        )
    }

    @Test
    fun `a second goal on the same day replaces the first`() = runTest(dispatcher) {
        val reading = habits.create(habit(goal = 1_000))
        habits.update(reading.copy(dailyGoal = 2_000))
        habits.update(reading.copy(dailyGoal = 3_000))

        assertEquals(listOf(3_000L), database.habitDao().observeGoals(reading.id).first().map { it.amount })
    }

    @Test
    fun `saving a habit without changing its goal adds no goal`() = runTest(dispatcher) {
        val reading = habits.create(habit())
        clock.today = monday.plusDays(1)
        habits.update(reading.copy(name = "Books"))

        assertEquals(1, database.habitDao().observeGoals(reading.id).first().size)
    }

    @Test
    fun `a goal set on a date that's now tomorrow can still be changed`() = runTest(dispatcher) {
        val reading = habits.create(habit(goal = 1_000))
        clock.today = monday.minusDays(1)
        habits.update(reading.copy(dailyGoal = 2_000))

        assertEquals(2_000, habits.observeById(reading.id).first()?.dailyGoal)
    }

    // Entries

    @Test
    fun `a day's total is the sum of its entries, by habit`() = runTest(dispatcher) {
        val reading = habits.create(habit(name = "Reading"))
        val coffee = habits.create(habit(name = "Coffee"))
        log(reading, amount = 100)
        log(reading, amount = 250)
        log(reading, amount = 999, date = monday.minusDays(1))
        log(coffee, amount = 50)

        assertEquals(mapOf(reading.id to 350L, coffee.id to 50L), entries.observeTotals(monday).first())
    }

    @Test
    fun `the whole history starts at the habit's first goal or entry`() = runTest(dispatcher) {
        val reading = habits.create(habit())
        suspend fun firstDay() = entries.observeDays(reading.id, from = null, to = monday).first().first()
        assertEquals(HabitDay(date = monday, total = 0, goal = 1_000), firstDay())

        log(reading, amount = 100, date = monday.minusDays(3))
        assertEquals(HabitDay(date = monday.minusDays(3), total = 100, goal = null), firstDay())
        assertEquals(4, entries.observeDays(reading.id, from = null, to = monday).first().size)
    }

    @Test
    fun `a deleted entry can be added again, and only then does the habit have entries`() = runTest(dispatcher) {
        val reading = habits.create(habit())
        val entry = log(reading, amount = 100)
        assertTrue(entries.hasEntries(reading.id))

        entries.delete(entry.id)
        assertFalse(entries.hasEntries(reading.id))

        entries.add(entry)
        assertEquals(listOf(entry), entries.observeEntries(reading.id, monday).first())
    }

    @Test
    fun `an entry can be edited, moved to another day and deleted`() = runTest(dispatcher) {
        val reading = habits.create(habit())
        val entry = log(reading, amount = 100)
        assertEquals(listOf(entry), entries.observeEntries(reading.id, monday).first())

        val moved = entry.copy(amount = 300, date = monday.minusDays(1))
        entries.update(moved)
        assertEquals(emptyList(), entries.observeEntries(reading.id, monday).first())
        assertEquals(listOf(moved), entries.observeEntries(reading.id, monday.minusDays(1)).first())

        entries.delete(entry.id)
        assertEquals(emptyMap(), entries.observeTotals(monday.minusDays(1)).first())
        assertFailsWith<AppErrorException> { entries.update(moved) }
    }

    @Test
    fun `an entry needs an amount above zero and a habit that exists`() = runTest(dispatcher) {
        val reading = habits.create(habit())

        val invalid = assertFailsWith<AppErrorException> { log(reading, amount = 0) }.error
        assertEquals(AppError.ValidationError.AmountNotPositive, invalid)

        habits.delete(reading.id)
        val orphan = assertFailsWith<AppErrorException> { log(reading, amount = 100) }.error
        assertEquals(AppError.Local(AppError.LocalType.NOT_FOUND), orphan)
    }

    @Test
    fun `a row never sent to a backend stays to be created when edited`() = runTest(dispatcher) {
        val reading = habits.create(habit())
        habits.update(reading.copy(name = "Books"))

        val saved = assertNotNull(database.habitDao().getById(reading.id))
        assertEquals(PendingSyncState.PENDING_CREATE, saved.pendingSyncState)
        assertEquals(PendingSyncState.PENDING_UPDATE, PendingSyncState.SYNCED.afterUpdate())
    }
}
