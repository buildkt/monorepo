package com.buildkt.mvi.android

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.buildkt.mvi.Reducer
import com.buildkt.mvi.SideEffectMap
import com.buildkt.mvi.StateHistoryStorage
import com.buildkt.mvi.StateSnapshot
import com.buildkt.mvi.StateStream
import com.buildkt.mvi.TimeTravelMiddleware
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    data class TestState(val count: Int = 0)
    sealed class TestIntent {
        object Increment : TestIntent()
    }

    class TestViewModel(initialState: TestState) :
        ViewModel<TestState, TestIntent>(
            initialState = initialState,
            reducer = Reducer { state, intent ->
                when (intent) {
                    TestIntent.Increment -> state.copy(count = state.count + 1)
                }
            },
            sideEffects = SideEffectMap { null }
        )

    @BeforeEach
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is correct`() = runTest {
        val viewModel = TestViewModel(TestState(5))
        assertEquals(TestState(5), viewModel.uiState.value)
    }

    @Test
    fun `onIntent updates state`() = runTest {
        val viewModel = TestViewModel(TestState(0))
        viewModel.onIntent(TestIntent.Increment)

        // Wait for coroutine in stateHolder to finish
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(TestState(1), viewModel.uiState.value)
    }

    private class RecordingStorage : StateHistoryStorage<TestState, TestIntent> {
        val saved = mutableListOf<List<StateSnapshot<TestState, TestIntent>>>()

        override suspend fun saveHistory(history: List<StateSnapshot<TestState, TestIntent>>) {
            saved += history
        }

        override suspend fun loadHistory(): List<StateSnapshot<TestState, TestIntent>> = emptyList()

        override suspend fun clearHistory() = Unit
    }

    private class PersistingViewModel(storage: RecordingStorage, persistenceScope: CoroutineScope?) :
        ViewModel<TestState, TestIntent>(
            initialState = TestState(),
            reducer = Reducer { state, _ -> state.copy(count = state.count + 1) },
            sideEffects = SideEffectMap { null },
            middlewares = listOf(
                TimeTravelMiddleware(enable = true, maxHistorySize = 10, preloadedStates = emptyList()),
            ),
            stateHistoryStorage = storage,
            persistenceScope = persistenceScope,
        )

    /** Creates the ViewModel in a store, sends one intent, then clears the store, which calls `onCleared`. */
    private fun clearAfterOneIntent(storage: RecordingStorage, persistenceScope: CoroutineScope?) {
        val store = ViewModelStore()
        val factory = viewModelFactory { initializer { PersistingViewModel(storage, persistenceScope) } }
        val viewModel = ViewModelProvider.create(store, factory)[PersistingViewModel::class]
        viewModel.onIntent(TestIntent.Increment)
        testDispatcher.scheduler.advanceUntilIdle()

        store.clear()
        testDispatcher.scheduler.advanceUntilIdle()
    }

    @Test
    fun `clearing the ViewModel saves the history on the injected persistence scope`() {
        val storage = RecordingStorage()
        val persistenceScope = CoroutineScope(SupervisorJob() + testDispatcher)

        clearAfterOneIntent(storage, persistenceScope)

        assertEquals(1, storage.saved.size)
        assertEquals(TestState(1), storage.saved.single().last().state)
        persistenceScope.cancel()
    }

    @Test
    fun `without a persistence scope nothing is saved on clear`() {
        val storage = RecordingStorage()

        clearAfterOneIntent(storage, persistenceScope = null)

        assertTrue(storage.saved.isEmpty())
    }

    @Test
    fun `stream opens once per key, from the state`() = runTest {
        val viewModel = TestViewModel(TestState(0))
        var opened = 0
        val doubled = StateStream<TestState, Int> { state, _ ->
            opened++
            state.map { it.count * 2 }
        }

        val first = viewModel.stream("doubled", doubled)
        val again = viewModel.stream("doubled", doubled)
        viewModel.onIntent(TestIntent.Increment)
        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, opened)
        assertSame(first, again)
        assertEquals(2, first.first())
    }

    @Test
    fun `streams with different keys open separately`() = runTest {
        val viewModel = TestViewModel(TestState(3))

        val count = viewModel.stream("count", StateStream<TestState, Int> { state, _ -> state.map { it.count } })
        val negated = viewModel.stream("negated", StateStream<TestState, Int> { state, _ -> state.map { -it.count } })

        assertEquals(3, count.first())
        assertEquals(-3, negated.first())
    }
}
