package com.buildkt.habittrack.feature.habitlist

import com.buildkt.habittrack.domain.ActiveTimer
import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppErrorException
import com.buildkt.habittrack.domain.Habit
import com.buildkt.habittrack.domain.HabitIcon
import com.buildkt.habittrack.domain.HabitType
import com.buildkt.habittrack.domain.repository.HabitRepository
import com.buildkt.habittrack.domain.repository.TimerRepository
import com.buildkt.mvi.DefaultStateHolder
import com.buildkt.mvi.android.NavigationEvent
import java.time.Clock
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** The side effects running with the reducer, as they do in the app. */
@OptIn(ExperimentalCoroutinesApi::class)
class HabitListTest {

    private val habits = FakeHabitRepository(listOf("a", "b", "c").map(::habit))

    private val timers = FakeTimerRepository()

    private val error = AppError.Local(AppError.LocalType.DISK_FULL)

    private fun TestScope.screen() = Screen(scope = this, sideEffects = HabitListSideEffects(habits, timers))

    @Test
    fun `a moved habit is in its new place at once, and is saved there`() = runTest {
        val screen = screen()
        habits.saveMillis = 100

        // Two quick moves: each is relative to the one before
        screen.send(HabitListIntent.HabitMoved("a", toIndex = 2), HabitListIntent.HabitMoved("c", toIndex = 0))
        assertEquals(listOf("c", "b", "a"), screen.active)

        advanceTimeBy(1_000)
        assertEquals(listOf("c", "b", "a"), habits.saved.value.map { it.id })
        assertEquals(listOf("c", "b", "a"), screen.active)
    }

    @Test
    fun `a move that can't be saved is taken back`() = runTest {
        val screen = screen()
        habits.error = error

        screen.send(HabitListIntent.HabitMoved("a", toIndex = 2))

        assertEquals(listOf("a", "b", "c"), screen.active)
        assertEquals(HabitListMessage.Failed(error), screen.state.message)
    }

    @Test
    fun `an archived habit can be restored`() = runTest {
        val screen = screen()

        screen.send(HabitListIntent.Archive("b"))
        assertEquals(listOf("a", "c"), screen.active)
        assertEquals(listOf("b"), screen.archived)
        assertEquals(HabitListMessage.Archived(habit("b")), screen.state.message)

        screen.send(HabitListIntent.Restore("b"))
        assertEquals(emptyList(), screen.archived)
        assertEquals(setOf("a", "b", "c"), screen.active?.toSet())
    }

    @Test
    fun `a habit isn't archived while it's timed, or the session would be out of reach`() = runTest {
        timers.active.value = ActiveTimer.start(habitId = "b", clock = Clock.systemUTC())
        val screen = screen()

        screen.send(HabitListIntent.Archive("b"))
        assertEquals(listOf("a", "b", "c"), screen.active)
        assertEquals(HabitListMessage.TimerActive(habit("b")), screen.state.message)

        // The others can be
        screen.send(HabitListIntent.Archive("c"))
        assertEquals(listOf("a", "b"), screen.active)
    }

    @Test
    fun `failures are shown, and a dismissed message doesn't remove a newer one`() = runTest {
        val screen = screen()
        habits.error = error

        screen.send(HabitListIntent.Archive("b"))
        assertEquals(HabitListMessage.Failed(error), screen.state.message)
        screen.send(HabitListIntent.MessageDismissed(HabitListMessage.Archived(habit("a"))))
        assertEquals(HabitListMessage.Failed(error), screen.state.message)
        screen.send(HabitListIntent.MessageDismissed(HabitListMessage.Failed(error)))
        assertNull(screen.state.message)

        screen.send(HabitListIntent.Restore("b"))
        assertEquals(HabitListMessage.Failed(error), screen.state.message)
        screen.send(HabitListIntent.HabitSelected("a"))
        assertNull(screen.state.message)
    }

    @Test
    fun `habits that can't be read show why, and can be retried`() = runTest {
        habits.error = error
        val screen = screen()
        assertEquals(error, screen.state.loadError)

        habits.error = null
        screen.send(HabitListIntent.Load)
        assertNull(screen.state.loadError)
        assertEquals(listOf("a", "b", "c"), screen.active)
    }
}

private fun habit(id: String) = Habit(
    id = id,
    name = id,
    icon = HabitIcon.OTHER,
    type = HabitType.DURATION,
    unitLabel = null,
    dailyGoal = 600,
    quickAddAmounts = emptyList(),
)

@OptIn(ExperimentalCoroutinesApi::class)
private class Screen(private val scope: TestScope, sideEffects: HabitListSideEffects) {

    private val holder = DefaultStateHolder<HabitListUiState, HabitListIntent, NavigationEvent>(
        initialState = HabitListUiState(),
        reducer = HabitListReducer,
        sideEffects = sideEffects,
        coroutineScope = scope.backgroundScope,
    )

    val state: HabitListUiState get() = holder.uiState.value

    val active: List<String>? get() = state.habits?.active?.map { it.id }

    val archived: List<String>? get() = state.habits?.archived?.map { it.id }

    init {
        send(HabitListIntent.Load)
    }

    fun send(vararg intents: HabitListIntent) {
        intents.forEach(holder::onIntent)
        scope.runCurrent()
    }
}

private class FakeHabitRepository(habits: List<Habit>) : HabitRepository {

    /** Thrown by every call while it's set. */
    var error: AppError? = null

    /** How long saving a move takes. */
    var saveMillis = 0L

    val saved = MutableStateFlow(habits)

    private fun failIfAsked() {
        error?.let { throw AppErrorException(it) }
    }

    private fun observe(isArchived: Boolean): Flow<List<Habit>> = saved.map { habits ->
        failIfAsked()
        habits.filter { it.isArchived == isArchived }
    }

    override fun observeActive(): Flow<List<Habit>> = observe(isArchived = false)

    override fun observeArchived(): Flow<List<Habit>> = observe(isArchived = true)

    override suspend fun move(id: String, toIndex: Int) {
        failIfAsked()
        delay(saveMillis)
        saved.update { habits -> habits.move(fromIndex = habits.indexOfFirst { it.id == id }, toIndex = toIndex) }
    }

    override suspend fun setArchived(id: String, isArchived: Boolean) {
        failIfAsked()
        saved.update { habits -> habits.map { if (it.id == id) it.copy(isArchived = isArchived) else it } }
    }

    override fun observeById(id: String): Flow<Habit?> = error("Not used")
    override suspend fun create(habit: Habit): Habit = error("Not used")
    override suspend fun update(habit: Habit) = error("Not used")
    override suspend fun delete(id: String) = error("Not used")
}

private class FakeTimerRepository : TimerRepository {

    val active = MutableStateFlow<ActiveTimer?>(null)

    override fun observeActive(): Flow<ActiveTimer?> = active
    override suspend fun save(timer: ActiveTimer) = error("Not used")
    override suspend fun clear() = error("Not used")
}
