package com.buildkt.mvi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

/** Pins down the state a side effect receives, as the `SideEffect` KDoc and the README describe it. */
@OptIn(ExperimentalCoroutinesApi::class)
class SideEffectStateTest {

    private data class State(val query: String = "")

    private data class QueryChanged(val text: String)

    private val reducer = Reducer<State, QueryChanged> { state, intent -> state.copy(query = intent.text) }

    @Test
    fun `a side effect receives the state from before its intent was reduced`() =
        TestScope(StandardTestDispatcher()).runTest {
            val seen = mutableListOf<String>()
            val holder = DefaultStateHolder<State, QueryChanged, Nothing>(
                initialState = State(query = "a"),
                reducer = reducer,
                sideEffects = { sideEffect<State, QueryChanged> { state, _ -> null.also { seen += state.query } } },
                coroutineScope = backgroundScope,
            )

            holder.onIntent(QueryChanged(text = "ab"))
            runCurrent()

            assertEquals("ab", holder.uiState.value.query)
            assertEquals(listOf("a"), seen)
        }

    @Test
    fun `a running side effect keeps its state while later intents are reduced`() =
        TestScope(StandardTestDispatcher()).runTest {
            val seenAfterDelay = mutableListOf<String>()
            val slow = sideEffect<State, QueryChanged> { state, _ ->
                delay(timeMillis = 1_000)
                null.also { seenAfterDelay += state.query }
            }
            val holder = DefaultStateHolder<State, QueryChanged, Nothing>(
                initialState = State(),
                reducer = reducer,
                sideEffects = { intent -> slow.takeIf { intent.text == "first" } },
                coroutineScope = backgroundScope,
            )

            holder.onIntent(QueryChanged(text = "first"))
            runCurrent()
            holder.onIntent(QueryChanged(text = "second"))
            advanceTimeBy(delayTimeMillis = 2_000)

            assertEquals("second", holder.uiState.value.query)
            assertEquals(listOf(""), seenAfterDelay)
        }
}
