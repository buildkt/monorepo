package com.buildkt.habittrack.feature.progress

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.repository.HabitEntryRepository
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.mvi.DefaultStateHolder
import com.buildkt.mvi.android.NavigationEvent
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** The side effects running with the reducer, as they do in the app, on virtual time. */
@OptIn(ExperimentalCoroutinesApi::class)
class ProgressTest {

    private val defaultLocale = Locale.getDefault()

    private val monday = LocalDate.of(2026, 3, 2)

    private val habits = FakeHabitRepository()

    private val entries = FakeHabitEntryRepository()

    // Its weeks start on Monday
    @BeforeTest
    fun setUp() = Locale.setDefault(Locale.UK)

    @AfterTest
    fun tearDown() = Locale.setDefault(defaultLocale)

    /** The state holder, opened at noon on [today] like the app does it. */
    private fun TestScope.screen(today: LocalDate): Screen {
        val start = today.atTime(12, 0).toInstant(ZoneOffset.UTC)
        val clock = object : Clock() {
            override fun getZone(): ZoneId = ZoneOffset.UTC
            override fun withZone(zone: ZoneId): Clock = error("Not used")
            override fun instant(): Instant = start.plusMillis(testScheduler.currentTime)
        }

        return Screen(scope = this, sideEffects = ProgressSideEffects(habits, entries, clock))
    }

    @Test
    fun `it opens on this week, with every habit in the user's order`() = runTest {
        habits.active.value = listOf(habit("b"), habit("a"))
        entries.totals.value = mapOf(("a" to monday) to 100L, ("a" to monday.plusDays(1)) to 99L)

        val week = screen(today = monday.plusDays(2)).state.week

        assertEquals((0L..6L).map { monday.plusDays(it) }, week?.days)
        assertEquals(listOf("b" to 0, "a" to 1), week?.habits?.map { it.habit.id to it.daysMet })
    }

    @Test
    fun `the week starts on the day it does where the user lives`() = runTest {
        Locale.setDefault(Locale.US)

        // A Sunday starts a new week in the US, and ends one in the UK
        assertEquals(monday.minusDays(1), screen(today = monday.minusDays(1)).state.week?.days?.first())

        Locale.setDefault(Locale.UK)
        assertEquals(monday.minusDays(7), screen(today = monday.minusDays(1)).state.week?.days?.first())
    }

    @Test
    fun `earlier weeks can be opened, but none after this one`() = runTest {
        val screen = screen(today = monday)

        screen.send(ProgressIntent.WeekChanged(weeksAgo = 1), ProgressIntent.WeekChanged(weeksAgo = 2))
        assertEquals(monday.minusWeeks(2), screen.state.week?.days?.first())

        // The week that was left doesn't come back when something changes
        habits.active.value = listOf(habit("new"))
        runCurrent()
        assertEquals(monday.minusWeeks(2), screen.state.week?.days?.first())

        screen.send(ProgressIntent.WeekChanged(weeksAgo = -1))
        assertEquals(0, screen.state.weeksAgo)
        assertEquals(monday, screen.state.week?.days?.first())
    }

    @Test
    fun `this week becomes the new one at midnight`() = runTest {
        val screen = screen(today = monday.plusDays(6))
        assertEquals(monday, screen.state.week?.days?.first())

        advanceTimeBy(Duration.ofHours(12).toMillis() + 1)

        assertEquals(monday.plusDays(7), screen.state.week?.days?.first())
        assertEquals(monday.plusDays(7), screen.state.week?.today)
    }

    @Test
    fun `it follows what is logged and which habits are active, down to none`() = runTest {
        habits.active.value = listOf(habit("a"))
        val screen = screen(today = monday)
        assertEquals(listOf(0), screen.state.week?.habits?.map { it.daysMet })

        entries.totals.value = mapOf(("a" to monday) to 100L)
        runCurrent()
        assertEquals(listOf(1), screen.state.week?.habits?.map { it.daysMet })

        habits.active.value = emptyList()
        runCurrent()
        assertEquals(emptyList(), screen.state.week?.habits)
    }

    @Test
    fun `a failure is shown, and can be retried`() = runTest {
        val error = AppError.Local(AppError.LocalType.IO_ERROR)
        habits.active.value = listOf(habit("a"))
        entries.error = error
        val screen = screen(today = monday)
        assertEquals(error, screen.state.loadError)

        entries.error = null
        screen.send(ProgressIntent.WeekChanged(weeksAgo = 0))
        assertNull(screen.state.loadError)
        assertEquals(1, screen.state.week?.habits?.size)
    }

    private fun habit(id: String) = Habit(
        id = id,
        name = id,
        icon = HabitIcon.OTHER,
        type = HabitType.NUMBER,
        unitLabel = null,
        dailyGoal = 100,
        quickAddAmounts = emptyList(),
    )
}

@OptIn(ExperimentalCoroutinesApi::class)
private class Screen(private val scope: TestScope, sideEffects: ProgressSideEffects) {

    private val holder = DefaultStateHolder<ProgressUiState, ProgressIntent, NavigationEvent>(
        initialState = ProgressUiState(),
        reducer = ProgressReducer,
        sideEffects = sideEffects,
        coroutineScope = scope.backgroundScope,
    )

    val state: ProgressUiState get() = holder.uiState.value

    init {
        send(ProgressIntent.WeekChanged(weeksAgo = 0))
    }

    fun send(vararg intents: ProgressIntent) {
        intents.forEach(holder::onIntent)
        scope.runCurrent()
    }
}

private class FakeHabitRepository : HabitRepository {

    val active = MutableStateFlow(emptyList<Habit>())

    override fun observeActive(): Flow<List<Habit>> = active
    override fun observeArchived(): Flow<List<Habit>> = error("Not used")
    override fun observeById(id: String): Flow<Habit?> = error("Not used")
    override suspend fun create(habit: Habit): Habit = error("Not used")
    override suspend fun update(habit: Habit) = error("Not used")
    override suspend fun move(id: String, toIndex: Int) = error("Not used")
    override suspend fun setArchived(id: String, isArchived: Boolean) = error("Not used")
    override suspend fun delete(id: String) = error("Not used")
}

private class FakeHabitEntryRepository : HabitEntryRepository {

    /** Thrown when reading while it's set. */
    var error: AppError? = null

    /** By habit ID and date. Every day has a goal of 100. */
    val totals = MutableStateFlow(emptyMap<Pair<String, LocalDate>, Long>())

    override fun observeDays(habitId: String, from: LocalDate?, to: LocalDate): Flow<List<HabitDay>> =
        totals.map { totals ->
            error?.let { throw AppErrorException(it) }
            generateSequence(from) { it.plusDays(1) }
                .takeWhile { it <= to }
                .map { HabitDay(date = it, total = totals[habitId to it] ?: 0, goal = 100) }
                .toList()
        }

    override fun observeEntries(habitId: String, date: LocalDate): Flow<List<HabitEntry>> = error("Not used")
    override fun observeTotals(date: LocalDate): Flow<Map<String, Long>> = error("Not used")
    override suspend fun hasEntries(habitId: String): Boolean = error("Not used")
    override suspend fun add(entry: HabitEntry): HabitEntry = error("Not used")
    override suspend fun update(entry: HabitEntry) = error("Not used")
    override suspend fun delete(id: String) = error("Not used")
}
