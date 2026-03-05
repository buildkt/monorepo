package com.buildkt.habit.feature.habitlist

import com.buildkt.habit.domain.Habit
import com.buildkt.habit.domain.StreakFrequency
import com.buildkt.habit.domain.StreakGoal
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class HabitListReducerTest {

    private val testHabit = Habit(
        id = "habit-1",
        name = "Test Habit",
        description = "A test habit",
        streakGoal = StreakGoal(StreakFrequency.DAILY, completionsPerDay = 1),
        colorHex = "#FF0000",
        categoryIds = listOf("health"),
        reminders = emptyList(),
        startedAtMillis = null,
        reminderMessage = null,
        incrementStep = 1,
    )

    @Test
    fun `PaneLaunched should set isLoading to true`() {
        val initialState = HabitListUiState(isLoading = false)

        val newState = HabitListReducer.reduce(initialState, HabitListIntent.PaneLaunched)

        assertTrue(newState.isLoading)
    }

    @Test
    fun `LoadHabitsResult Success should update habits and clear loading`() {
        val initialState = HabitListUiState(isLoading = true, error = "previous error")
        val habitWithCompletions = HabitWithCompletions(testHabit, setOf(100L, 101L))
        val intent = HabitListIntent.LoadHabitsResult.Success(
            habits = listOf(habitWithCompletions),
            currentEpochDay = 100L,
        )

        val newState = HabitListReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals(1, newState.habits.size)
        assertEquals(testHabit.id, newState.habits.first().habit.id)
        assertEquals(100L, newState.selectedEpochDay)
        assertNull(newState.error)
    }

    @Test
    fun `LoadHabitsResult Failure should set error and clear loading`() {
        val initialState = HabitListUiState(isLoading = true)
        val errorMessage = "Failed to load habits"
        val intent = HabitListIntent.LoadHabitsResult.Failure(errorMessage)

        val newState = HabitListReducer.reduce(initialState, intent)

        assertFalse(newState.isLoading)
        assertEquals(errorMessage, newState.error)
    }

    @Test
    fun `CategorySelected should update selectedCategoryId`() {
        val initialState = HabitListUiState(selectedCategoryId = "health")

        val newState = HabitListReducer.reduce(
            initialState,
            HabitListIntent.CategorySelected("fitness")
        )

        assertEquals("fitness", newState.selectedCategoryId)
    }

    @Test
    fun `DateSelected should update selectedEpochDay`() {
        val initialState = HabitListUiState(selectedEpochDay = 100L)

        val newState = HabitListReducer.reduce(
            initialState,
            HabitListIntent.DateSelected(200L)
        )

        assertEquals(200L, newState.selectedEpochDay)
    }

    @Test
    fun `CompletionsUpdated should update specific habit completions`() {
        val habit1 = HabitWithCompletions(testHabit, setOf(100L))
        val habit2 = HabitWithCompletions(testHabit.copy(id = "habit-2"), setOf(100L))
        val initialState = HabitListUiState(habits = listOf(habit1, habit2))
        val newCompletions = setOf(100L, 101L, 102L)

        val newState = HabitListReducer.reduce(
            initialState,
            HabitListIntent.CompletionsUpdated("habit-1", newCompletions)
        )

        assertEquals(newCompletions, newState.habits.first().completedEpochDays)
        assertEquals(setOf(100L), newState.habits[1].completedEpochDays)
    }

    @Test
    fun `navigation intents should not modify state`() {
        val initialState = HabitListUiState()

        val afterAddHabit = HabitListReducer.reduce(initialState, HabitListIntent.AddHabitClicked)
        val afterAnalytics = HabitListReducer.reduce(initialState, HabitListIntent.AnalyticsTabClicked)
        val afterSettings = HabitListReducer.reduce(initialState, HabitListIntent.SettingsTabClicked)

        assertEquals(initialState, afterAddHabit)
        assertEquals(initialState, afterAnalytics)
        assertEquals(initialState, afterSettings)
    }
}
