package com.buildkt.habittrack.feature.habitdetail

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitDay
import com.buildkt.habittrack.domain.HabitEntry
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.Streak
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

/** The screen's reducer and side effects running together, as they do in the app, on virtual time. */
@OptIn(ExperimentalCoroutinesApi::class)
class HabitDetailTest {

    private val today = LocalDate.of(2026, 3, 8)

    private val yesterday = today.minusDays(1)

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

    private val entries = FakeHabitEntryRepository(goal = 600)

    private lateinit var holder: DefaultStateHolder<HabitDetailUiState, HabitDetailIntent, NavigationEvent>

    private val state: HabitDetailUiState get() = holder.uiState.value

    private fun entry(id: String, amount: Long, date: LocalDate = today) = HabitEntry(
        id = id,
        habitId = meditation.id,
        amount = amount,
        date = date,
        loggedAt = date.atTime(9, 0).toInstant(ZoneOffset.UTC),
    )

    private fun TestScope.open() {
        val start = today.atTime(12, 0).toInstant(ZoneOffset.UTC)
        val clock = object : Clock() {
            override fun getZone(): ZoneId = ZoneOffset.UTC
            override fun withZone(zone: ZoneId): Clock = error("Not used")
            override fun instant(): Instant = start.plusMillis(testScheduler.currentTime)
        }
        holder = DefaultStateHolder(
            initialState = HabitDetailUiState(),
            reducer = HabitDetailReducer,
            sideEffects = HabitDetailSideEffects(habits, entries, clock),
            coroutineScope = backgroundScope,
        )
        send(HabitDetailIntent.Load(meditation.id))
    }

    private fun TestScope.send(vararg intents: HabitDetailIntent) {
        intents.forEach(holder::onIntent)
        runCurrent()
    }

    @Test
    fun `the screen opens on today, with the last seven days and the streaks of the whole history`() = runTest {
        // Four days in a row long ago, and two up to today
        val dates = (40L..43L).map { today.minusDays(it) } + yesterday + today
        entries.saved.value = dates.map { entry(id = "$it", amount = 600, date = it) }
        open()

        assertEquals(today, state.selectedDate)
        assertEquals(listOf("$today"), state.entries?.map { it.id })
        assertEquals((6L downTo 0L).map { today.minusDays(it) }, state.chartDays.map { it.date })
        assertEquals(Streak(current = 2, best = 4), state.history?.streak)

        send(HabitDetailIntent.RangeSelected(HistoryRange.MONTH))
        assertEquals(30, state.chartDays.size)
    }

    @Test
    fun `days before the habit existed are empty and have no goal`() {
        val history = HabitHistory(meditation, today, listOf(HabitDay(today, total = 60, goal = 600)))

        assertEquals(
            listOf(HabitDay(yesterday, total = 0, goal = null), HabitDay(today, total = 60, goal = 600)),
            history.lastDays(2),
        )
    }

    @Test
    fun `selecting a day lists its entries, and a shorter range goes back to today`() = runTest {
        val old = entry("old", amount = 60, date = today.minusDays(7))
        entries.saved.value = listOf(old, entry("new", amount = 60))
        open()

        send(HabitDetailIntent.RangeSelected(HistoryRange.MONTH), HabitDetailIntent.DaySelected(old.date))
        assertEquals(listOf(old), state.entries)
        assertEquals(60, state.selectedDay?.total)

        send(HabitDetailIntent.RangeSelected(HistoryRange.WEEK))
        assertEquals(today, state.selectedDate)
        assertEquals(listOf("new"), state.entries?.map { it.id })
    }

    @Test
    fun `the first day of the week stays selected when the range gets shorter`() = runTest {
        open()
        send(HabitDetailIntent.DaySelected(today.minusDays(6)), HabitDetailIntent.RangeSelected(HistoryRange.WEEK))

        assertEquals(today.minusDays(6), state.selectedDate)
    }

    @Test
    fun `returning to the screen keeps the selected day, and a new day selects itself`() = runTest {
        open()
        send(HabitDetailIntent.DaySelected(yesterday), HabitDetailIntent.Load(meditation.id))
        assertEquals(yesterday, state.selectedDate)

        advanceTimeBy(Duration.ofHours(13).toMillis())
        assertEquals(today.plusDays(1), state.selectedDate)
        assertEquals(today.plusDays(1), state.chartDays.last().date)
    }

    @Test
    fun `a missed entry is added to the selected day, once`() = runTest {
        open()
        send(
            HabitDetailIntent.DaySelected(yesterday),
            HabitDetailIntent.AddEntry,
            HabitDetailIntent.EntryTextChanged("10"),
        )
        send(HabitDetailIntent.EntrySaved, HabitDetailIntent.EntrySaved)

        val added = entries.saved.value.single()
        assertEquals(yesterday, added.date)
        assertEquals(600, added.amount)
        assertEquals(listOf(added), state.entries)
        assertNull(state.editor)
        assertEquals(Streak(current = 1, best = 1), state.history?.streak)
    }

    @Test
    fun `an entry can be edited, and keeps its seconds when its text isn't changed`() = runTest {
        val session = entry("session", amount = 754)
        entries.saved.value = listOf(session)
        open()

        send(HabitDetailIntent.EntryClicked(session))
        assertEquals("12", state.editor?.text)
        send(HabitDetailIntent.EntrySaved)
        assertEquals(listOf(session), entries.saved.value)

        send(
            HabitDetailIntent.EntryClicked(session),
            HabitDetailIntent.EntryTextChanged("20"),
            HabitDetailIntent.EntrySaved,
        )
        assertEquals(listOf(session.copy(amount = 1_200)), entries.saved.value)
    }

    @Test
    fun `an invalid amount keeps the sheet open and saves nothing`() = runTest {
        open()
        send(HabitDetailIntent.AddEntry, HabitDetailIntent.EntryTextChanged("0"), HabitDetailIntent.EntrySaved)

        assertEquals(AppError.ValidationError.AmountNotPositive, state.editor?.error)
        assertEquals(false, state.editor?.isSaving)
        assertEquals(emptyList(), entries.saved.value)
    }

    @Test
    fun `a deleted entry can be put back as it was`() = runTest {
        val session = entry("session", amount = 600)
        entries.saved.value = listOf(session)
        open()

        send(HabitDetailIntent.EntryDeleted(session))
        assertEquals(emptyList(), state.entries)
        assertEquals(HabitDetailSnackbar.EntryDeleted(session), state.snackbar)

        send(HabitDetailIntent.UndoEntryDeleted(session))
        assertEquals(listOf(session), state.entries)
        assertNull(state.snackbar)
    }

    @Test
    fun `the habit is deleted only once confirmed, without an error on the way out`() = runTest {
        open()
        send(HabitDetailIntent.DeleteHabitClicked, HabitDetailIntent.DeleteHabitDismissed)
        assertEquals(meditation, habits.saved.value)

        send(HabitDetailIntent.DeleteHabitClicked, HabitDetailIntent.DeleteHabitConfirmed)
        assertNull(habits.saved.value)
        assertNull(state.loadError)
    }

    @Test
    fun `failures are shown, and loading can be retried`() = runTest {
        val error = AppError.Local(AppError.LocalType.IO_ERROR)
        entries.error = error
        open()
        assertEquals(error, state.loadError)

        entries.error = null
        send(HabitDetailIntent.Load(meditation.id))
        assertNull(state.loadError)
        assertEquals(emptyList(), state.entries)

        habits.error = error
        send(HabitDetailIntent.DeleteHabitClicked, HabitDetailIntent.DeleteHabitConfirmed)
        assertEquals(HabitDeletion.NONE, state.deletion)
        assertEquals(HabitDetailSnackbar.Failed(error), state.snackbar)

        habits.saved.value = null
        send(HabitDetailIntent.Load(meditation.id))
        assertEquals(AppError.Local(AppError.LocalType.NOT_FOUND), state.loadError)
    }
}

private class FakeHabitRepository(habit: Habit) : HabitRepository {

    val saved = MutableStateFlow<Habit?>(habit)

    /** Thrown when deleting, while it's set. */
    var error: AppError? = null

    override fun observeActive(): Flow<List<Habit>> = error("Not used")
    override fun observeArchived(): Flow<List<Habit>> = error("Not used")
    override suspend fun move(id: String, toIndex: Int) = error("Not used")
    override suspend fun setArchived(id: String, isArchived: Boolean) = error("Not used")
    override fun observeById(id: String): Flow<Habit?> = saved
    override suspend fun create(habit: Habit): Habit = error("Not used")
    override suspend fun update(habit: Habit) = error("Not used")

    override suspend fun delete(id: String) {
        error?.let { throw AppErrorException(it) }
        saved.value = null
    }
}

private class FakeHabitEntryRepository(private val goal: Long) : HabitEntryRepository {

    /** Thrown when reading, while it's set. */
    var error: AppError? = null

    val saved = MutableStateFlow(emptyList<HabitEntry>())

    override fun observeEntries(habitId: String, date: LocalDate): Flow<List<HabitEntry>> = saved.map { entries ->
        error?.let { throw AppErrorException(it) }
        entries.filter { it.date == date }
    }

    override fun observeDays(habitId: String, from: LocalDate?, to: LocalDate): Flow<List<HabitDay>> =
        saved.map { entries ->
            error?.let { throw AppErrorException(it) }
            val first = from ?: entries.minOfOrNull { it.date } ?: to
            generateSequence(first) { it.plusDays(1) }.takeWhile { it <= to }
                .map { date -> HabitDay(date, entries.filter { it.date == date }.sumOf { it.amount }, goal) }
                .toList()
        }

    override fun observeTotals(date: LocalDate): Flow<Map<String, Long>> = error("Not used")

    override suspend fun hasEntries(habitId: String): Boolean = error("Not used")

    override suspend fun add(entry: HabitEntry): HabitEntry =
        entry.copy(id = entry.id.ifBlank { "added" }).also { saved.value += it }

    override suspend fun update(entry: HabitEntry) {
        saved.value = saved.value.map { if (it.id == entry.id) entry else it }
    }

    override suspend fun delete(id: String) {
        saved.value = saved.value.filterNot { it.id == id }
    }
}
