package com.buildkt.habittrack.feature.today

import com.buildkt.habittrack.domain.ActiveTimer
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.repository.TimerRepository
import com.buildkt.mvi.DefaultStateHolder
import com.buildkt.mvi.android.NavigationEvent
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** The side effects running with the reducer, as they do in the app, on virtual time. */
@OptIn(ExperimentalCoroutinesApi::class)
class TodaySideEffectsTest {

    private val monday = LocalDate.of(2026, 3, 2)

    private val entries = FakeHabitEntryRepository()

    private val timers = FakeTimerRepository()

    private fun TestScope.clockAt(start: LocalDateTime) = VirtualClock(
        start = start.atZone(ZoneId.of("Europe/Amsterdam")).toInstant(),
        elapsedMillis = { testScheduler.currentTime },
    )

    private fun TestScope.screen(
        clock: Clock = clockAt(monday.atTime(12, 0)),
        habits: List<Habit> = listOf(water),
    ) = Screen(
        scope = this,
        sideEffects = TodaySideEffects(FakeHabitRepository(habits), entries, timers, clock),
    )

    private fun Screen.timers() = state.habits?.map { it.timer }

    @Test
    fun `a quick add updates the total, and undo takes it back`() = runTest {
        val screen = screen()
        assertEquals(0, screen.total)

        screen.send(TodayIntent.QuickAdd(water.id, amount = 250))
        screen.send(TodayIntent.QuickAdd(water.id, amount = 500))
        assertEquals(750, screen.total)
        assertEquals(TodaySnackbar.Logged("entry-2", water, amount = 500), screen.state.snackbar)

        screen.send(TodayIntent.UndoLastEntry("entry-2"))
        assertEquals(250, screen.total)
    }

    @Test
    fun `another amount is logged once, even when Save is tapped twice`() = runTest {
        val screen = screen()
        screen.send(TodayIntent.OtherAmountClicked(water.id))
        screen.send(TodayIntent.OtherAmountChanged("330"))

        screen.send(TodayIntent.OtherAmountSaved, TodayIntent.OtherAmountSaved)

        assertEquals(330, screen.total)
        assertNull(screen.state.otherAmount)
    }

    @Test
    fun `an invalid amount keeps the sheet open and logs nothing`() = runTest {
        val screen = screen()
        screen.send(TodayIntent.OtherAmountClicked(water.id))
        screen.send(TodayIntent.OtherAmountChanged("0"))
        screen.send(TodayIntent.OtherAmountSaved)

        assertEquals(AppError.ValidationError.AmountNotPositive, screen.state.otherAmount?.error)
        assertEquals(0, screen.total)
    }

    @Test
    fun `at midnight the totals start again, and new amounts count towards the new day`() = runTest {
        val screen = screen(clock = clockAt(monday.atTime(23, 59)))
        screen.send(TodayIntent.QuickAdd(water.id, amount = 250))
        advanceTimeBy(Duration.ofSeconds(59).toMillis())
        assertEquals(250, screen.total)

        advanceTimeBy(Duration.ofSeconds(2).toMillis())
        assertEquals(0, screen.total)

        screen.send(TodayIntent.QuickAdd(water.id, amount = 500))
        assertEquals(500, screen.total)
        assertEquals(listOf(monday, monday.plusDays(1)), entries.saved.value.map { it.date })
    }

    @Test
    fun `midnight is right on the day the clocks change`() = runTest {
        // In Amsterdam, 29 March 2026 lasts 23 hours
        val screen = screen(clock = clockAt(LocalDate.of(2026, 3, 29).atStartOfDay()))
        screen.send(TodayIntent.QuickAdd(water.id, amount = 250))

        advanceTimeBy(Duration.ofHours(23).toMillis() - 1)
        assertEquals(250, screen.total)
        advanceTimeBy(2)
        assertEquals(0, screen.total)
    }

    @Test
    fun `returning to the app on another day shows that day`() = runTest {
        // Asleep, the phone's clock moves on but the wait for midnight doesn't
        val clock = clockAt(monday.atTime(12, 0))
        val screen = screen(clock = clock)
        screen.send(TodayIntent.QuickAdd(water.id, amount = 250))

        clock.asleep = Duration.ofDays(1)
        runCurrent()
        assertEquals(250, screen.total)

        screen.send(TodayIntent.Load)
        assertEquals(0, screen.total)
    }

    @Test
    fun `starting the timer opens it, and only one habit can be timed at a time`() = runTest {
        val reading = meditation.copy(id = "reading")
        val screen = screen(habits = listOf(water, meditation, reading))
        assertEquals(listOf(null, TimerStatus.READY, TimerStatus.READY), screen.timers())

        screen.send(TodayIntent.StartTimer(meditation.id))
        assertEquals(TodayIntent.OpenTimer(meditation.id), screen.intents.last { it !is TodayIntent.LoadResult })
        assertEquals(listOf(null, TimerStatus.RUNNING, null), screen.timers())

        timers.active.value = timers.active.value?.pause(Instant.now())
        runCurrent()
        assertEquals(listOf(null, TimerStatus.PAUSED, null), screen.timers())
    }

    @Test
    fun `a session of a habit that was deleted, or isn't measured in time anymore, is ignored`() = runTest {
        val screen = screen(habits = listOf(meditation, meditation.copy(id = "changed", type = HabitType.NUMBER)))

        listOf("deleted", "changed").forEach { habitId ->
            timers.active.value = ActiveTimer.start(habitId, clockAt(monday.atTime(12, 0)))
            runCurrent()
            assertEquals(listOf(TimerStatus.READY, null), screen.timers())
        }
    }

    @Test
    fun `a timer that can't be started shows an error`() = runTest {
        val screen = screen(habits = listOf(meditation))
        val error = AppError.Local(AppError.LocalType.DISK_FULL)
        timers.error = error

        screen.send(TodayIntent.StartTimer(meditation.id))

        assertEquals(TodaySnackbar.Failed(error), screen.state.snackbar)
        assertEquals(listOf<TimerStatus?>(TimerStatus.READY), screen.timers())
    }

    @Test
    fun `failures are shown, and loading can be retried`() = runTest {
        val error = AppError.Local(AppError.LocalType.DISK_FULL)
        entries.error = error
        val screen = screen()
        assertEquals(error, screen.state.loadError)

        entries.error = null
        screen.send(TodayIntent.Load)
        assertNull(screen.state.loadError)
        assertEquals(0, screen.total)

        entries.error = error
        screen.send(TodayIntent.QuickAdd(water.id, amount = 250))
        assertEquals(TodaySnackbar.Failed(error), screen.state.snackbar)

        screen.send(TodayIntent.SnackbarDismissed(TodaySnackbar.Failed(error)))
        screen.send(TodayIntent.UndoLastEntry("entry-1"))
        assertEquals(TodaySnackbar.Failed(error), screen.state.snackbar)
    }
}

/** Today's state holder, opened like the app does it. */
@OptIn(ExperimentalCoroutinesApi::class)
private class Screen(private val scope: TestScope, sideEffects: TodaySideEffects) {

    /** Everything the screen received, including what its side effects sent. */
    val intents = mutableListOf<TodayIntent>()

    private val holder = DefaultStateHolder<TodayUiState, TodayIntent, NavigationEvent>(
        initialState = TodayUiState(),
        reducer = { state, intent ->
            intents += intent
            TodayReducer.reduce(state, intent)
        },
        sideEffects = sideEffects,
        coroutineScope = scope.backgroundScope,
    )

    val state: TodayUiState get() = holder.uiState.value

    val total: Long? get() = state.habits?.single()?.total

    init {
        send(TodayIntent.Load)
    }

    fun send(vararg intents: TodayIntent) {
        intents.forEach(holder::onIntent)
        scope.runCurrent()
    }
}

private class VirtualClock(private val start: Instant, private val elapsedMillis: () -> Long) : Clock() {

    var asleep: Duration = Duration.ZERO

    override fun getZone(): ZoneId = ZoneId.of("Europe/Amsterdam")

    override fun withZone(zone: ZoneId): Clock = error("Not used")

    override fun instant(): Instant = start.plusMillis(elapsedMillis()).plus(asleep)
}

private class FakeHabitRepository(private val habits: List<Habit>) : HabitRepository {
    override fun observeActive(): Flow<List<Habit>> = flowOf(habits)
    override fun observeArchived(): Flow<List<Habit>> = error("Not used")
    override suspend fun move(id: String, toIndex: Int) = error("Not used")
    override suspend fun setArchived(id: String, isArchived: Boolean) = error("Not used")
    override fun observeById(id: String): Flow<Habit?> = error("Not used")
    override suspend fun create(habit: Habit): Habit = error("Not used")
    override suspend fun update(habit: Habit) = error("Not used")
    override suspend fun delete(id: String) = error("Not used")
}

private class FakeTimerRepository : TimerRepository {

    /** Thrown when saving while it's set. */
    var error: AppError? = null

    val active = MutableStateFlow<ActiveTimer?>(null)

    override fun observeActive(): Flow<ActiveTimer?> = active

    override suspend fun save(timer: ActiveTimer) {
        error?.let { throw AppErrorException(it) }
        active.value = timer
    }

    override suspend fun clear() = error("Not used")
}

private class FakeHabitEntryRepository : HabitEntryRepository {

    /** Thrown by every call while it's set. */
    var error: AppError? = null

    val saved = MutableStateFlow(emptyList<HabitEntry>())

    private var added = 0

    private fun failIfAsked() {
        error?.let { throw AppErrorException(it) }
    }

    override fun observeEntries(habitId: String, date: LocalDate): Flow<List<HabitEntry>> = error("Not used")

    override fun observeDays(habitId: String, from: LocalDate?, to: LocalDate): Flow<List<HabitDay>> = error("Not used")

    override fun observeTotals(date: LocalDate): Flow<Map<String, Long>> = saved.map { entries ->
        failIfAsked()
        val byHabit = entries.filter { it.date == date }.groupBy { it.habitId }
        byHabit.mapValues { (_, logged) -> logged.sumOf { it.amount } }
    }

    override suspend fun hasEntries(habitId: String): Boolean = error("Not used")

    override suspend fun add(entry: HabitEntry): HabitEntry {
        failIfAsked()
        return entry.copy(id = "entry-${++added}").also { saved.value += it }
    }

    override suspend fun update(entry: HabitEntry) = error("Not used")

    override suspend fun delete(id: String) {
        failIfAsked()
        saved.value = saved.value.filterNot { it.id == id }
    }
}
