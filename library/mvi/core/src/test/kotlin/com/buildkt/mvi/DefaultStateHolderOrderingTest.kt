package com.buildkt.mvi

import java.util.concurrent.Executors
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.withTimeout

class DefaultStateHolderOrderingTest {

    private sealed interface Intent {
        data class Append(val value: Int) : Intent

        data object Slow : Intent

        data object SlowDone : Intent
    }

    private val appendReducer = Reducer<List<Int>, Intent> { state, intent ->
        when (intent) {
            is Intent.Append -> state + intent.value
            Intent.Slow -> state + -1
            Intent.SlowDone -> state + -2
        }
    }

    @Test
    fun `intents are reduced in arrival order without lost updates on a multi-threaded dispatcher`() {
        val executor = Executors.newFixedThreadPool(8)
        val scope = CoroutineScope(SupervisorJob() + executor.asCoroutineDispatcher())
        try {
            val holder = DefaultStateHolder<List<Int>, Intent, Nothing>(
                initialState = emptyList(),
                reducer = appendReducer,
                sideEffects = { null },
                coroutineScope = scope,
            )

            repeat(times = INTENT_COUNT) { holder.onIntent(Intent.Append(value = it)) }

            val finalState = runBlocking {
                withTimeout(timeMillis = 10_000) { holder.uiState.first { it.size == INTENT_COUNT } }
            }
            assertEquals((0 until INTENT_COUNT).toList(), finalState)
        } finally {
            scope.cancel()
            executor.shutdownNow()
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    @Test
    fun `a slow side effect does not hold up the reduction of later intents`() =
        TestScope(StandardTestDispatcher()).runTest {
            val sideEffects = SideEffectMap<List<Int>, Intent, Nothing> { intent ->
                if (intent == Intent.Slow) {
                    SideEffect { _, _ ->
                        delay(timeMillis = 1_000)
                        SideEffectResult.NewIntent(Intent.SlowDone)
                    }
                } else {
                    null
                }
            }
            val holder = DefaultStateHolder<List<Int>, Intent, Nothing>(
                initialState = emptyList(),
                reducer = appendReducer,
                sideEffects = sideEffects,
                coroutineScope = backgroundScope,
            )

            holder.onIntent(Intent.Slow)
            holder.onIntent(Intent.Append(value = 1))
            runCurrent()

            assertEquals(listOf(-1, 1), holder.uiState.value)

            advanceTimeBy(delayTimeMillis = 1_001)

            assertEquals(listOf(-1, 1, -2), holder.uiState.value)
        }

    private companion object {
        const val INTENT_COUNT = 10_000
    }
}
