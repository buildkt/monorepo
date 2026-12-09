package com.buildkt.mvi

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultStateHolderNavigationTest {

    private sealed interface Intent {
        data class Open(val id: Int) : Intent
    }

    private sealed interface Destination {
        data class Detail(val id: Int) : Destination
    }

    private fun TestScope.holder() = DefaultStateHolder<Unit, Intent, Destination>(
        initialState = Unit,
        reducer = { state, _ -> state },
        sideEffects = { intent ->
            SideEffect { _, _ ->
                intent as Intent.Open
                SideEffectResult.Navigation(Destination.Detail(id = intent.id))
            }
        },
        coroutineScope = backgroundScope,
    )

    @Test
    fun `events emitted while nobody collects reach the next collector in order`() =
        TestScope(UnconfinedTestDispatcher()).runTest {
            val holder = holder()

            // E.g. a side effect finishing during a configuration change, before the UI collects again.
            holder.onIntent(Intent.Open(id = 1))
            holder.onIntent(Intent.Open(id = 2))

            assertEquals(
                listOf(Destination.Detail(id = 1), Destination.Detail(id = 2)),
                holder.navigationEvents.take(count = 2).toList(),
            )
        }

    @Test
    fun `each event is delivered once, not replayed to a later collector`() =
        TestScope(UnconfinedTestDispatcher()).runTest {
            val holder = holder()
            holder.onIntent(Intent.Open(id = 1))
            assertEquals(Destination.Detail(id = 1), holder.navigationEvents.first())

            val laterCollector = mutableListOf<Destination>()
            val job = launch { holder.navigationEvents.collect { laterCollector += it } }
            holder.onIntent(Intent.Open(id = 2))
            job.cancel()

            assertEquals(listOf<Destination>(Destination.Detail(id = 2)), laterCollector)
        }
}
