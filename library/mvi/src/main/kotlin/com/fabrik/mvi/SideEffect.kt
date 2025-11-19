package com.fabrik.mvi

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.mapNotNull

/**
 * A SideEffect is a suspendable unit of work that is executed outside of the Reducer.
 * It takes the current state and the triggering intent as context and produces a
 * SideEffectResult, which is then processed by the ViewModel.
 */
fun interface SideEffect<S, I> {

    suspend operator fun invoke(state: S, intent: I): SideEffectResult<I>
}

/**
 * Represents a sealed hierarchy for the possible outcomes of a side effect.
 * A side effect can result in a new Intent, a stream of Intents, a navigation
 * action, or nothing at all.
 */
sealed interface SideEffectResult<out I> {
    data object NoOp : SideEffectResult<Nothing>
    data class NewIntent<I>(val intent: I) : SideEffectResult<I>
    data class NewIntents<I>(val intents: Flow<I>) : SideEffectResult<I>
    data class Navigation(val event: NavigationEvent) : SideEffectResult<Nothing>
}

/**
 * A SideEffect that executes multiple other side effects in parallel.
 *
 * It collects the results from all child side effects and emits them as a flow of new intents.
 * This is perfect for when a single user action needs to trigger multiple independent data loads.
 */
class ParallelSideEffect<S, I : Any> internal constructor(
    private vararg val sideEffects: SideEffect<S, I>?
) : SideEffect<S, I> {

    override suspend fun invoke(state: S, intent: I): SideEffectResult<I> = coroutineScope {
        // 1. Launch all non-null side effects in parallel
        val deferredResults = sideEffects.filterNotNull().map { async { it(state, intent) } }
        // 2. Await all results
        val results = deferredResults.map { it.await() }

        // 3. Process the results and extract the new intents
        val newIntents = results.asFlow().mapNotNull { result ->
            when (result) {
                is SideEffectResult.NewIntent -> result.intent
                // Note: This implementation doesn't currently support nested ParallelSideEffects.
                else -> null
            }
        }

        // 4. Return the flow of intents
        SideEffectResult.NewIntents(newIntents)
    }
}


/**
 * Creates a SideEffect that executes multiple other side effects in parallel.
 *
 * @param sideEffects A vararg of `SideEffect` instances to be executed concurrently.
 */
fun <S, I : Any> parallelSideEffect(vararg sideEffects: SideEffect<S, I>?): SideEffect<S, I> {
    return ParallelSideEffect(*sideEffects)
}

/**
 * Creates a SideEffect that performs a one-shot async operation and may return a single new Intent.
 *
 * @param block A suspendable lambda that receives the current state and the triggering intent.
 *              If it returns a non-null Intent, it will be dispatched. If null, it becomes a NoOp.
 */
fun <S, I> OneShotSideEffect(block: suspend (state: S, intent: I) -> I?): SideEffect<S, I> = SideEffect { state, intent ->
    block(state, intent)?.let { SideEffectResult.NewIntent(intent = it) } ?: SideEffectResult.NoOp
}

/**
 * Creates a SideEffect that starts an observable stream of work and emits multiple new Intents over time.
 *
 * @param block A lambda that receives the current state and returns a Flow of Intents.
 */
fun <S, I> ObservableSideEffect(block: (state: S) -> Flow<I>): SideEffect<S, I> = SideEffect { state, _ ->
    SideEffectResult.NewIntents(intents = block(state))
}

/**
 * Creates a SideEffect that triggers a navigation event. The route can be built dynamically
 * using the state and the triggering intent.
 *
 * @param block A lambda that constructs the navigation route string.
 */
fun <S, I> NavigationSideEffect(block: (state: S, intent: I) -> String): SideEffect<S, I> = SideEffect { state, intent ->
    SideEffectResult.Navigation(NavigationEvent.Route(route = block(state, intent)))
}

/**
 * Creates a SideEffect that triggers a navigation pop back event.
 */
fun <S, I> PopBackSideEffect(): SideEffect<S, I> = SideEffect { _, _ -> SideEffectResult.Navigation(NavigationEvent.PopBack) }

/**
 * A default SideEffect that does nothing.
 */
fun <S, I> NoOpSideEffect(): SideEffect<S, I> = SideEffect { _, _ -> SideEffectResult.NoOp }
