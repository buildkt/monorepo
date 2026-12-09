package com.buildkt.mvi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultStateHolderTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val testScope = TestScope(testDispatcher)

    sealed class TestIntent {
        object Increment : TestIntent()
        object AsyncIncrement : TestIntent()
        object NavIntent : TestIntent()
    }

    data class TestState(val count: Int = 0)

    sealed class TestNavEvent {
        object GoBack : TestNavEvent()
    }

    @Test
    fun `initial state is correct`() = testScope.runTest {
        val stateHolder = DefaultStateHolder<TestState, TestIntent, TestNavEvent>(
            initialState = TestState(),
            reducer = { state, _ -> state },
            sideEffects = { null },
            coroutineScope = backgroundScope
        )

        assertEquals(TestState(0), stateHolder.uiState.value)
    }

    @Test
    fun `onIntent updates state via reducer`() = testScope.runTest {
        val reducer = Reducer<TestState, TestIntent> { state, intent ->
            when (intent) {
                TestIntent.Increment -> state.copy(count = state.count + 1)
                else -> state
            }
        }

        val stateHolder = DefaultStateHolder<TestState, TestIntent, TestNavEvent>(
            initialState = TestState(),
            reducer = reducer,
            sideEffects = { null },
            coroutineScope = backgroundScope
        )

        stateHolder.onIntent(TestIntent.Increment)

        assertEquals(TestState(1), stateHolder.uiState.value)
    }

    @Test
    fun `side effect can dispatch new intent`() = testScope.runTest {
        val reducer = Reducer<TestState, TestIntent> { state, intent ->
            when (intent) {
                TestIntent.Increment -> state.copy(count = state.count + 1)
                else -> state
            }
        }

        val sideEffects = SideEffectMap<TestState, TestIntent, TestNavEvent> { intent ->
            if (intent == TestIntent.AsyncIncrement) {
                SideEffect { _, _ -> SideEffectResult.NewIntent(TestIntent.Increment) }
            } else {
                null
            }
        }

        val stateHolder = DefaultStateHolder<TestState, TestIntent, TestNavEvent>(
            initialState = TestState(),
            reducer = reducer,
            sideEffects = sideEffects,
            coroutineScope = backgroundScope
        )

        stateHolder.onIntent(TestIntent.AsyncIncrement)

        assertEquals(TestState(1), stateHolder.uiState.value)
    }

    @Test
    fun `side effect can dispatch navigation event`() = testScope.runTest {
        val sideEffects = SideEffectMap<TestState, TestIntent, TestNavEvent> { intent ->
            if (intent == TestIntent.NavIntent) {
                SideEffect { _, _ -> SideEffectResult.Navigation(TestNavEvent.GoBack) }
            } else {
                null
            }
        }

        val stateHolder = DefaultStateHolder<TestState, TestIntent, TestNavEvent>(
            initialState = TestState(),
            reducer = { state, _ -> state },
            sideEffects = sideEffects,
            coroutineScope = backgroundScope
        )

        val navEvents = mutableListOf<TestNavEvent>()
        val job = launch {
            stateHolder.navigationEvents.collect { navEvents.add(it) }
        }

        stateHolder.onIntent(TestIntent.NavIntent)

        assertEquals<List<TestNavEvent>>(listOf(TestNavEvent.GoBack), navEvents)
        job.cancel()
    }

    @Test
    fun `side effect can dispatch both intent and navigation`() = testScope.runTest {
        val reducer = Reducer<TestState, TestIntent> { state, intent ->
            when (intent) {
                TestIntent.Increment -> state.copy(count = state.count + 1)
                else -> state
            }
        }

        val sideEffects = SideEffectMap<TestState, TestIntent, TestNavEvent> { intent ->
            if (intent == TestIntent.NavIntent) {
                SideEffect { _, _ ->
                    val nav: SideEffectResult<TestIntent, TestNavEvent> = SideEffectResult.Navigation(
                        TestNavEvent.GoBack
                    )
                    nav + SideEffectResult.NewIntent(TestIntent.Increment)
                }
            } else {
                null
            }
        }

        val stateHolder = DefaultStateHolder<TestState, TestIntent, TestNavEvent>(
            initialState = TestState(),
            reducer = reducer,
            sideEffects = sideEffects,
            coroutineScope = backgroundScope
        )

        val navEvents = mutableListOf<TestNavEvent>()
        val job = launch {
            stateHolder.navigationEvents.collect { navEvents.add(it) }
        }

        stateHolder.onIntent(TestIntent.NavIntent)

        assertEquals(TestState(1), stateHolder.uiState.value)
        assertEquals<List<TestNavEvent>>(listOf(TestNavEvent.GoBack), navEvents)
        job.cancel()
    }

    @Test
    fun `restoreState updates current state`() = testScope.runTest {
        val stateHolder = DefaultStateHolder<TestState, TestIntent, TestNavEvent>(
            initialState = TestState(0),
            reducer = { state, _ -> state },
            sideEffects = { null },
            coroutineScope = backgroundScope
        )

        stateHolder.restoreState(TestState(10))

        assertEquals(TestState(10), stateHolder.uiState.value)
    }
}
