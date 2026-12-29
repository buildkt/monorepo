package com.buildkt.habittrack.feature.timer

import com.buildkt.habittrack.domain.ActiveTimer
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.repository.TimerRepository
import com.buildkt.mvi.DefaultStateHolder
import com.buildkt.mvi.android.NavigationEvent
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** The screen's reducer and side effects running together, as they do in the app, on virtual time. */
@OptIn(ExperimentalCoroutinesApi::class)
class TimerTest {

    private val today = LocalDate.of(2026, 3, 8)

    private val meditation = Habit(
        id = "meditation",
        name = "Meditation",
        icon = HabitIcon.MEDITATION,
        type = HabitType.DURATION,
        unitLabel = null,
        dailyGoal = 600,
        quickAddAmounts = emptyList(),
    )

    private val habits = FakeHabitRepository(meditation)

    private val entries = FakeHabitEntryRepository()

    private val timers = FakeTimerRepository()

    private val intents = mutableListOf<TimerIntent>()

    private lateinit var holder: DefaultStateHolder<TimerUiState, TimerIntent, NavigationEvent>

    private val state: TimerUiState get() = holder.uiState.value

    private val hasEnded: Boolean get() = TimerIntent.SessionEnded in intents

    /** Opens the screen on a session that has just started, as Today does. */
    private fun TestScope.open(start: LocalDateTime = today.atTime(12, 0), hasSession: Boolean = true) {
        val clock = object : Clock() {
            override fun getZone(): ZoneId = ZoneOffset.UTC
            override fun withZone(zone: ZoneId): Clock = error("Not used")
            override fun instant(): Instant = start.toInstant(ZoneOffset.UTC).plusMillis(testScheduler.currentTime)
        }
        if (hasSession) timers.active.value = ActiveTimer.start(meditation.id, clock)
        holder = DefaultStateHolder(
            initialState = TimerUiState(),
            reducer = { state, intent ->
                intents += intent
                TimerReducer.reduce(state, intent)
            },
            sideEffects = TimerSideEffects(habits, entries, timers, clock),
            coroutineScope = backgroundScope,
        )
        send(TimerIntent.Load(meditation.id))
    }

    private fun TestScope.send(vararg intents: TimerIntent) {
        intents.forEach(holder::onIntent)
        runCurrent()
    }

    private fun TestScope.wait(seconds: Long) {
        advanceTimeBy(seconds * 1_000)
        runCurrent()
    }

    @Test
    fun `the time counts up every second, on top of what was logged that day`() = runTest {
        entries.saved.value = listOf(HabitEntry("old", meditation.id, amount = 540, today, Instant.EPOCH))
        open()
        assertEquals(0, state.session?.elapsedSeconds)

        wait(seconds = 1)
        assertEquals(1, state.session?.elapsedSeconds)
        assertEquals(541, state.session?.totalSeconds)
        assertEquals(false, state.session?.isGoalMet)

        wait(seconds = 59)
        assertEquals(60, state.session?.elapsedSeconds)
        assertEquals(true, state.session?.isGoalMet)
        assertEquals(1f, state.session?.progress)
    }

    @Test
    fun `finishing logs the time without the pauses, and ends the session`() = runTest {
        open()
        wait(seconds = 90)
        send(TimerIntent.Pause)
        wait(seconds = 300)
        assertEquals(90, state.session?.elapsedSeconds)

        send(TimerIntent.Start)
        wait(seconds = 30)
        send(TimerIntent.Finish, TimerIntent.Finish)

        val entry = entries.saved.value.single()
        assertEquals(120, entry.amount)
        assertEquals(today, entry.date)
        assertNull(timers.active.value)
        assertEquals(1, intents.count { it is TimerIntent.SessionEnded })
        assertEquals(120, state.session?.elapsedSeconds, "The time stays while the screen closes")
    }

    @Test
    fun `a session that crosses midnight counts towards the day it started`() = runTest {
        open(start = today.atTime(23, 55))
        wait(seconds = 600)
        send(TimerIntent.Finish)

        assertEquals(listOf(today to 600L), entries.saved.value.map { it.date to it.amount })
    }

    @Test
    fun `it stops counting while nobody sees it, and catches up`() = runTest {
        open()
        send(TimerIntent.Load(meditation.id, isVisible = false))
        val received = intents.size
        wait(seconds = 60)
        assertEquals(received, intents.size)

        send(TimerIntent.Load(meditation.id))
        assertEquals(60, state.session?.elapsedSeconds)
    }

    @Test
    fun `discarding asks first, and logs nothing`() = runTest {
        open()
        wait(seconds = 60)

        send(TimerIntent.Discard)
        assertEquals(true, state.isConfirmingDiscard)
        send(TimerIntent.DiscardDismissed)
        assertEquals(false, state.isConfirmingDiscard)
        assertFalse(hasEnded)

        send(TimerIntent.Discard, TimerIntent.DiscardConfirmed)
        assertEquals(true, hasEnded)
        assertNull(timers.active.value)
        assertEquals(emptyList(), entries.saved.value)
    }

    @Test
    fun `a session that couldn't be cleared can be finished again, and is logged once`() = runTest {
        val error = AppError.Local(AppError.LocalType.IO_ERROR)
        open()
        wait(seconds = 60)

        timers.error = error
        send(TimerIntent.Finish)
        assertEquals(error, state.actionError)
        assertFalse(state.isEnding)
        assertFalse(hasEnded)

        timers.error = null
        send(TimerIntent.ActionErrorDismissed)
        assertNull(state.actionError)
        wait(seconds = 10)
        send(TimerIntent.Finish)
        assertEquals(listOf(70L), entries.saved.value.map { it.amount })
        assertEquals(true, hasEnded)
    }

    @Test
    fun `without a session, it can be started here`() = runTest {
        open(hasSession = false)
        assertNull(state.session?.timer)

        send(TimerIntent.Start)
        wait(seconds = 5)
        assertEquals(true, state.session?.timer?.isRunning)
        assertEquals(5, state.session?.elapsedSeconds)
    }

    @Test
    fun `a habit that was deleted or isn't measured in time can't be timed`() = runTest {
        val notFound = AppError.Local(AppError.LocalType.NOT_FOUND)

        habits.habit = null
        open()
        assertEquals(notFound, state.loadError)

        habits.habit = meditation.copy(type = HabitType.NUMBER)
        open()
        assertEquals(notFound, state.loadError)
    }
}

private class FakeHabitRepository(var habit: Habit?) : HabitRepository {
    override fun observeActive(): Flow<List<Habit>> = error("Not used")
    override fun observeArchived(): Flow<List<Habit>> = error("Not used")
    override suspend fun move(id: String, toIndex: Int) = error("Not used")
    override suspend fun setArchived(id: String, isArchived: Boolean) = error("Not used")
    override fun observeById(id: String): Flow<Habit?> = MutableStateFlow(habit)
    override suspend fun create(habit: Habit): Habit = error("Not used")
    override suspend fun update(habit: Habit) = error("Not used")
    override suspend fun delete(id: String) = error("Not used")
}

private class FakeTimerRepository : TimerRepository {

    /** Thrown by every write while it's set. */
    var error: AppError? = null

    val active = MutableStateFlow<ActiveTimer?>(null)

    override fun observeActive(): Flow<ActiveTimer?> = active

    override suspend fun save(timer: ActiveTimer) = write(timer)

    override suspend fun clear() = write(null)

    private fun write(timer: ActiveTimer?) {
        error?.let { throw AppErrorException(it) }
        active.value = timer
    }
}

private class FakeHabitEntryRepository : HabitEntryRepository {

    val saved = MutableStateFlow(emptyList<HabitEntry>())

    override fun observeEntries(habitId: String, date: LocalDate): Flow<List<HabitEntry>> = error("Not used")

    override fun observeDays(habitId: String, from: LocalDate?, to: LocalDate): Flow<List<HabitDay>> = error("Not used")

    override fun observeTotals(date: LocalDate): Flow<Map<String, Long>> = saved.map { entries ->
        entries.filter { it.date == date }.groupBy { it.habitId }.mapValues { (_, day) -> day.sumOf { it.amount } }
    }

    override suspend fun hasEntries(habitId: String): Boolean = error("Not used")

    /** Like the real one, it replaces an entry with the same ID. */
    override suspend fun add(entry: HabitEntry): HabitEntry {
        saved.value = saved.value.filterNot { it.id == entry.id } + entry
        return entry
    }

    override suspend fun update(entry: HabitEntry) = error("Not used")

    override suspend fun delete(id: String) = error("Not used")
}
