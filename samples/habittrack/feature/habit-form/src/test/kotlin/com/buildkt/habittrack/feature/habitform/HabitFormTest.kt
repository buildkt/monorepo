package com.buildkt.habittrack.feature.habitform

import com.buildkt.habittrack.domain.AppError
import com.buildkt.habittrack.domain.AppError.ValidationError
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
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** The form's reducer and side effects running together, as they do in the app. */
@OptIn(ExperimentalCoroutinesApi::class)
class HabitFormTest {

    private val water = Habit(
        id = "water",
        name = "Water",
        icon = HabitIcon.WATER,
        type = HabitType.VOLUME,
        unitLabel = null,
        dailyGoal = 2_000,
        quickAddAmounts = listOf(250, 500),
        position = 4,
    )

    private val habits = FakeHabitRepository()

    private val entries = FakeHabitEntryRepository()

    private lateinit var holder: DefaultStateHolder<HabitFormUiState, HabitFormIntent, NavigationEvent>

    private val state: HabitFormUiState get() = holder.uiState.value

    private fun TestScope.open(habitId: String? = null) {
        holder = DefaultStateHolder(
            initialState = HabitFormUiState(),
            reducer = HabitFormReducer,
            sideEffects = HabitFormSideEffects(habits, entries),
            coroutineScope = backgroundScope,
        )
        send(HabitFormIntent.Load(habitId))
    }

    private fun TestScope.send(vararg intents: HabitFormIntent) {
        intents.forEach(holder::onIntent)
        runCurrent()
    }

    @Test
    fun `a new habit is created from what was typed, once`() = runTest {
        open()
        assertTrue(state.isLoaded)

        send(
            HabitFormIntent.NameChanged(" Reading "),
            HabitFormIntent.UnitLabelChanged("pages "),
            HabitFormIntent.GoalChanged("20"),
            HabitFormIntent.QuickAddAmountChanged(index = 0, text = "5"),
            HabitFormIntent.QuickAddAmountChanged(index = 2, text = "2,5"),
        )
        send(HabitFormIntent.Save, HabitFormIntent.Save)

        val reading = Habit(
            id = "",
            name = "Reading",
            icon = HabitIcon.OTHER,
            type = HabitType.NUMBER,
            unitLabel = "pages",
            dailyGoal = 2_000,
            quickAddAmounts = listOf(500, 250),
        )
        assertEquals(listOf(reading), habits.created)
    }

    @Test
    fun `every broken rule is shown at once, and each one goes when its field changes`() = runTest {
        open()
        send(HabitFormIntent.QuickAddAmountChanged(index = 1, text = "0"), HabitFormIntent.Save)

        assertEquals(
            setOf(ValidationError.EmptyName, ValidationError.GoalNotPositive, ValidationError.AmountNotPositive),
            state.errors,
        )
        assertFalse(state.isSaving)
        assertEquals(emptyList(), habits.created)

        send(HabitFormIntent.NameChanged("Reading"), HabitFormIntent.GoalChanged("20"))
        assertEquals(setOf(ValidationError.AmountNotPositive), state.errors)
        send(HabitFormIntent.QuickAddAmountChanged(index = 1, text = ""))
        assertEquals(emptySet(), state.errors)
    }

    @Test
    fun `amounts are read in the unit of the chosen type, which only names a number's`() = runTest {
        open()
        send(
            HabitFormIntent.NameChanged("Stretching"),
            HabitFormIntent.UnitLabelChanged("times"),
            HabitFormIntent.GoalChanged("15"),
            HabitFormIntent.TypeSelected(HabitType.DURATION),
            HabitFormIntent.Save,
        )

        val stretching = habits.created.single()
        assertEquals(900, stretching.dailyGoal)
        assertNull(stretching.unitLabel)
    }

    @Test
    fun `editing fills the fields and keeps what the form doesn't show`() = runTest {
        habits.saved = water
        open(water.id)
        assertEquals("Water", state.name)
        assertEquals("2000", state.goal)
        assertEquals(listOf("250", "500", ""), state.quickAddAmounts)

        send(HabitFormIntent.GoalChanged("2500"), HabitFormIntent.Save)

        assertEquals(listOf(water.copy(dailyGoal = 2_500)), habits.updated)
        assertEquals(emptyList(), habits.created)
    }

    @Test
    fun `what was typed survives the screen being recreated`() = runTest {
        habits.saved = water
        open(water.id)
        send(HabitFormIntent.NameChanged("Tea"), HabitFormIntent.Load(water.id))

        assertEquals("Tea", state.name)
    }

    @Test
    fun `the type of a habit with entries can't be changed`() = runTest {
        habits.saved = water
        entries.hasEntries = true
        open(water.id)
        send(HabitFormIntent.TypeSelected(HabitType.NUMBER))

        assertTrue(state.isTypeLocked)
        assertEquals(HabitType.VOLUME, state.type)
    }

    @Test
    fun `an entry logged while the form is open locks the type too`() = runTest {
        habits.saved = water
        open(water.id)
        habits.error = ValidationError.TypeLocked
        send(HabitFormIntent.TypeSelected(HabitType.NUMBER), HabitFormIntent.Save)

        assertTrue(state.isTypeLocked)
        assertEquals(HabitType.VOLUME, state.type)
        assertEquals(ValidationError.TypeLocked, state.saveError)
    }

    @Test
    fun `a habit that can't be read or saved shows why, and can be retried`() = runTest {
        open(water.id)
        assertEquals(AppError.Local(AppError.LocalType.NOT_FOUND), state.loadError)

        habits.saved = water
        send(HabitFormIntent.Load(water.id))
        assertNull(state.loadError)
        assertTrue(state.isLoaded)

        val error = AppError.Local(AppError.LocalType.DISK_FULL)
        habits.error = error
        send(HabitFormIntent.Save)
        assertEquals(error, state.saveError)
        assertFalse(state.isSaving)

        habits.error = null
        send(HabitFormIntent.Save)
        assertEquals(listOf(water), habits.updated)
    }
}

private class FakeHabitRepository : HabitRepository {

    var saved: Habit? = null

    /** Thrown when saving, while it's set. */
    var error: AppError? = null

    val created = mutableListOf<Habit>()

    val updated = mutableListOf<Habit>()

    override fun observeActive(): Flow<List<Habit>> = error("Not used")
    override fun observeArchived(): Flow<List<Habit>> = error("Not used")
    override suspend fun move(id: String, toIndex: Int) = error("Not used")
    override suspend fun setArchived(id: String, isArchived: Boolean) = error("Not used")

    override fun observeById(id: String): Flow<Habit?> = flow { emit(saved?.takeIf { it.id == id }) }

    override suspend fun create(habit: Habit): Habit {
        error?.let { throw AppErrorException(it) }
        created += habit
        return habit.copy(id = "new")
    }

    override suspend fun update(habit: Habit) {
        error?.let { throw AppErrorException(it) }
        updated += habit
    }

    override suspend fun delete(id: String) = error("Not used")
}

private class FakeHabitEntryRepository : HabitEntryRepository {

    var hasEntries = false

    override suspend fun hasEntries(habitId: String): Boolean = hasEntries

    override fun observeEntries(habitId: String, date: LocalDate): Flow<List<HabitEntry>> = error("Not used")
    override fun observeDays(habitId: String, from: LocalDate?, to: LocalDate): Flow<List<HabitDay>> = error("Not used")
    override fun observeTotals(date: LocalDate): Flow<Map<String, Long>> = error("Not used")
    override suspend fun add(entry: HabitEntry): HabitEntry = error("Not used")
    override suspend fun update(entry: HabitEntry) = error("Not used")
    override suspend fun delete(id: String) = error("Not used")
}
