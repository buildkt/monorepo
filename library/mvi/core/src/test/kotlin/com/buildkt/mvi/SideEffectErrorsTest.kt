package com.buildkt.mvi

import kotlin.coroutines.cancellation.CancellationException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class SideEffectErrorsTest {

    private sealed interface Intent {
        data object Load : Intent

        data object Search : Intent

        data class Failed(val message: String?) : Intent
    }

    private val reducer = Reducer<List<String>, Intent> { state, intent ->
        if (intent is Intent.Failed) state + intent.message.orEmpty() else state
    }

    private val failing = SideEffectMap<List<String>, Intent, Nothing> { intent ->
        if (intent == Intent.Load) SideEffect { _, _ -> error("boom") } else null
    }

    private class RecordingMiddleware : Middleware<List<String>, Intent>() {
        val errors = mutableListOf<Throwable>()

        override suspend fun onSideEffectError(error: Throwable, intent: Intent) {
            errors += error
        }
    }

    @Test
    fun `without a handler an uncaught error still reaches the scope`() {
        val uncaught = mutableListOf<Throwable>()
        val scope = CoroutineScope(
            SupervisorJob() + UnconfinedTestDispatcher() + CoroutineExceptionHandler { _, e -> uncaught += e },
        )
        val recorder = RecordingMiddleware()
        val holder = DefaultStateHolder<List<String>, Intent, Nothing>(
            initialState = emptyList(),
            reducer = reducer,
            sideEffects = failing,
            middlewares = listOf(recorder),
            coroutineScope = scope,
        )

        holder.onIntent(Intent.Load)

        assertEquals(listOf("boom"), uncaught.map { it.message })
        assertEquals(listOf("boom"), recorder.errors.map { it.message })
        scope.cancel()
    }

    @Test
    fun `a handler recovers and its intent is dispatched`() = TestScope(UnconfinedTestDispatcher()).runTest {
        val recorder = RecordingMiddleware()
        val holder = DefaultStateHolder<List<String>, Intent, Nothing>(
            initialState = emptyList(),
            reducer = reducer,
            sideEffects = failing,
            middlewares = listOf(
                recorder,
                sideEffectErrorHandler { error, _ -> Intent.Failed(message = error.message) },
            ),
            coroutineScope = backgroundScope,
        )

        holder.onIntent(Intent.Load)

        assertEquals(listOf("boom"), holder.uiState.value)
        assertEquals(1, recorder.errors.size)
    }

    @Test
    fun `cancelling a side effect is not an error`() = TestScope(StandardTestDispatcher()).runTest {
        val recorder = RecordingMiddleware()
        val search = SideEffect<List<String>, Intent, Nothing> { _, _ -> awaitCancellation() }
            .withConcurrency(SideEffectConcurrency.LATEST)
        val holder = DefaultStateHolder<List<String>, Intent, Nothing>(
            initialState = emptyList(),
            reducer = reducer,
            sideEffects = { intent -> if (intent == Intent.Search) search else null },
            middlewares = listOf(recorder, sideEffectErrorHandler { _, _ -> Intent.Failed(message = "unexpected") }),
            coroutineScope = backgroundScope,
        )

        holder.onIntent(Intent.Search)
        holder.onIntent(Intent.Search) // cancels the first run
        runCurrent()
        advanceTimeBy(delayTimeMillis = 1_000)

        assertTrue(recorder.errors.isEmpty())
        assertEquals(emptyList(), holder.uiState.value)
    }

    @Test
    fun `runCatchingCancellable captures failures but rethrows cancellation`() {
        val failure = runCatchingCancellable { error("boom") }
        assertIs<IllegalStateException>(failure.exceptionOrNull())

        assertEquals(42, runCatchingCancellable { 42 }.getOrNull())

        assertFailsWith<CancellationException> { runCatchingCancellable { throw CancellationException("stop") } }
    }
}
