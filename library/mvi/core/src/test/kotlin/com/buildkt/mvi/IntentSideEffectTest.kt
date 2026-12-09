package com.buildkt.mvi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

class IntentSideEffectTest {

    private sealed interface Intent {
        data class Load(val id: Int) : Intent

        data object Refresh : Intent

        data class Loaded(val id: Int) : Intent
    }

    /** Shaped like a generated `SideEffectMap`: one typed property per intent, bound in `get`. */
    private class Map(
        val load: IntentSideEffect<List<Int>, Intent.Load, Intent, Nothing>? = null,
        val refresh: IntentSideEffect<List<Int>, Intent.Refresh, Intent, Nothing>? = null,
    ) : SideEffectMap<List<Int>, Intent, Nothing> {
        override fun get(intent: Intent): SideEffect<List<Int>, Intent, Nothing>? = when (intent) {
            is Intent.Load -> load?.boundTo(intent)
            is Intent.Refresh -> refresh?.boundTo(intent)
            else -> null
        }
    }

    private val reducer = Reducer<List<Int>, Intent> { state, intent ->
        if (intent is Intent.Loaded) state + intent.id else state
    }

    @Test
    fun `a typed side effect receives its intent subtype without a cast`() = TestScope(
        UnconfinedTestDispatcher()
    ).runTest {
        val holder = DefaultStateHolder<List<Int>, Intent, Nothing>(
            initialState = emptyList(),
            reducer = reducer,
            sideEffects = Map(
                load = sideEffect<List<Int>, Intent.Load, Intent> { _, intent -> Intent.Loaded(id = intent.id) },
            ),
            coroutineScope = backgroundScope,
        )

        holder.onIntent(Intent.Load(id = 7))

        assertEquals(listOf(7), holder.uiState.value)
    }

    @Test
    fun `a side effect for all intents fits a typed entry`() = TestScope(UnconfinedTestDispatcher()).runTest {
        // `sideEffect<S, I>` returns SideEffect<S, I, Nothing>, an IntentSideEffect<S, I, I, Nothing>: since the
        // handled intent type is contravariant, it is accepted where IntentSideEffect<S, Intent.Refresh, …> is expected.
        val forAllIntents = sideEffect<List<Int>, Intent> { _, _ -> Intent.Loaded(id = 1) }
        val holder = DefaultStateHolder<List<Int>, Intent, Nothing>(
            initialState = emptyList(),
            reducer = reducer,
            sideEffects = Map(refresh = forAllIntents),
            coroutineScope = backgroundScope,
        )

        holder.onIntent(Intent.Refresh)

        assertEquals(listOf(1), holder.uiState.value)
    }
}
