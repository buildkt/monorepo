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

@OptIn(ExperimentalCoroutinesApi::class)
class SideEffectConcurrencyTest {

    private sealed interface Intent {
        data class Work(val id: Int) : Intent

        data class Done(val id: Int) : Intent
    }

    private val reducer = Reducer<List<Int>, Intent> { state, intent ->
        if (intent is Intent.Done) state + intent.id else state
    }

    /** Takes [WORK_MILLIS], then reports its id as done. */
    private val work = sideEffect<List<Int>, Intent.Work, Intent> { _, intent ->
        delay(timeMillis = WORK_MILLIS)
        Intent.Done(id = intent.id)
    }

    private fun TestScope.holderRunning(sideEffect: IntentSideEffect<List<Int>, Intent.Work, Intent, Nothing>) =
        DefaultStateHolder<List<Int>, Intent, Nothing>(
            initialState = emptyList(),
            reducer = reducer,
            sideEffects = { intent -> if (intent is Intent.Work) sideEffect.boundTo(intent) else null },
            coroutineScope = backgroundScope,
        ).also { holder ->
            holder.onIntent(Intent.Work(id = 1))
            holder.onIntent(Intent.Work(id = 2))
            runCurrent()
        }

    @Test
    fun `parallel runs overlap and both complete`() = TestScope(StandardTestDispatcher()).runTest {
        val holder = holderRunning(work)

        advanceTimeBy(delayTimeMillis = WORK_MILLIS + 1)

        assertEquals(listOf(1, 2), holder.uiState.value)
    }

    @Test
    fun `latest cancels the run in progress`() = TestScope(StandardTestDispatcher()).runTest {
        val holder = holderRunning(work.latest())

        advanceTimeBy(delayTimeMillis = 10 * WORK_MILLIS)

        assertEquals(listOf(2), holder.uiState.value)
    }

    @Test
    fun `drop ignores new runs while one is in progress`() = TestScope(StandardTestDispatcher()).runTest {
        val holder = holderRunning(work.dropWhileRunning())

        advanceTimeBy(delayTimeMillis = 10 * WORK_MILLIS)

        assertEquals(listOf(1), holder.uiState.value)
    }

    @Test
    fun `queue runs one at a time in arrival order`() = TestScope(StandardTestDispatcher()).runTest {
        val holder = holderRunning(work.queued())

        advanceTimeBy(delayTimeMillis = WORK_MILLIS + 1)
        assertEquals(listOf(1), holder.uiState.value)

        advanceTimeBy(delayTimeMillis = WORK_MILLIS)
        assertEquals(listOf(1, 2), holder.uiState.value)
    }

    @Test
    fun `drop accepts a new run once the previous one finished`() = TestScope(StandardTestDispatcher()).runTest {
        val holder = holderRunning(work.dropWhileRunning())
        advanceTimeBy(delayTimeMillis = WORK_MILLIS + 1)

        holder.onIntent(Intent.Work(id = 3))
        advanceTimeBy(delayTimeMillis = WORK_MILLIS + 1)

        assertEquals(listOf(1, 3), holder.uiState.value)
    }

    private companion object {
        const val WORK_MILLIS = 100L
    }
}
