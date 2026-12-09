package com.buildkt.mvi

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge

/**
 * Defines a suspendable unit of work that is executed outside of the [Reducer].
 *
 * A `SideEffect` is responsible for all asynchronous or non-pure operations, such as:
 * - Network requests (API calls)
 * - Database interactions
 * - Navigation triggers
 * - Complex or long-running computations
 *
 * It receives the state and the triggering intent `I` as context, and returns
 * a [SideEffectResult] that dictates the next action in the MVI loop.
 *
 * ### Which state a side effect receives
 * The state from just before the reducer handled the triggering intent, and it stays that value while the side
 * effect runs: later reductions don't change it. A side effect that needs what its own intent carries reads it from
 * the intent, not from the state the reducer will build from it.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 * A `SideEffect` accepts any of the screen's intents. To handle one intent subtype with its properties typed, write an
 * [IntentSideEffect] instead: the generated `SideEffectMap` declares one per intent.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 * @param N The type of navigation events this side effect may emit. A side effect that never navigates is a
 *   `SideEffect<S, I, Nothing>`, which fits wherever a `SideEffect<S, I, N>` is expected.
 */
fun interface SideEffect<S, I, out N> : IntentSideEffect<S, I, I, N> {
    /**
     * Executes the side effect's logic.
     *
     * @param state The state from just before the reducer handled [intent]; see "Which state a side effect receives".
     * @param intent The intent that triggered this side effect.
     * @return A [SideEffectResult] representing the outcome of the operation.
     */
    override suspend operator fun invoke(
        state: S,
        intent: I,
    ): SideEffectResult<I, N>
}

/**
 * A side effect for one intent subtype [T] of the screen's intents [I]: it receives the intent already typed, so it
 * reads `intent.productId` without an `is` check or cast, and returns intents of the screen's type.
 *
 * The generated `SideEffectMap` declares an `IntentSideEffect<S, T, I, N>?` property per intent subtype `T`. Because
 * [T] is contravariant, a [SideEffect] for all intents (`IntentSideEffect<S, I, I, N>`) fits any of them too.
 *
 * @param S The type of the screen's state.
 * @param T The intent subtype this side effect handles.
 * @param I The type of the intents it produces (the screen's intent type).
 * @param N The type of navigation events it may emit.
 */
fun interface IntentSideEffect<S, in T, out I, out N> {
    /**
     * Executes the side effect's logic.
     *
     * @param state The screen state from before [intent] was reduced.
     * @param intent The intent that triggered this side effect.
     */
    suspend operator fun invoke(
        state: S,
        intent: T,
    ): SideEffectResult<I, N>
}

/**
 * Binds this side effect to an [intent] already known to be a [T], as a [SideEffect] the state holder can run.
 * Used by the generated `SideEffectMap.get`, after its `when` has matched the intent's type.
 */
fun <S, T : I, I, N> IntentSideEffect<S, T, I, N>.boundTo(intent: T): SideEffect<S, I, N> {
    val typed = this
    return SideEffect<S, I, N> { state, _ -> typed(state, intent) }.withConcurrency(typed.concurrency)
}

/**
 * Represents the possible outcomes of executing a [SideEffect].
 *
 * A side effect can result in:
 * - [NoOp]: No further action is required.
 * - [NewIntent]: A single new intent to be dispatched back into the MVI loop.
 * - [NewIntents]: A stream ([Flow]) of new intents to be dispatched over time.
 * - [Navigation]: A one-shot command for the UI to navigate to another screen.
 * - [Combined]: A combination of intents and navigation events.
 *
 * Multiple results can be combined using the `plus` operator, allowing a side effect to
 * trigger both navigation and a state update simultaneously.
 *
 * @param I The type of the intents produced by the side effect.
 * @param N The type of the navigation events produced by the side effect.
 */
sealed class SideEffectResult<out I, out N> {
    /**
     * Combines this result with another result.
     *
     * The combination logic ensures that intent streams are merged, while navigation
     * events are preserved (the latest navigation event takes precedence if multiple are combined).
     */
    @Suppress("UNCHECKED_CAST")
    operator fun plus(
        other: SideEffectResult<@UnsafeVariance I, @UnsafeVariance N>,
    ): SideEffectResult<I, N> {
        if (this is NoOp) return other
        if (other is NoOp) return this

        val intents1 = when (this) {
            is NewIntent -> flowOf(this.intent)
            is NewIntents -> this.intents
            is Combined -> this.intents ?: emptyFlow()
            else -> emptyFlow()
        }

        val intents2 = when (other) {
            is NewIntent -> flowOf(other.intent)
            is NewIntents -> other.intents
            is Combined -> other.intents ?: emptyFlow()
            else -> emptyFlow()
        }

        val nav1 = when (this) {
            is Navigation -> this.event
            is Combined -> this.navigation
            else -> null
        }

        val nav2 = when (other) {
            is Navigation -> other.event
            is Combined -> other.navigation
            else -> null
        }

        val mergedIntents = if (intents1 ==
            emptyFlow<Any>()
        ) {
            intents2
        } else if (intents2 == emptyFlow<Any>()) {
            intents1
        } else {
            merge(intents1, intents2)
        }
        val mergedNav = nav2 ?: nav1

        return when {
            mergedIntents != emptyFlow<Any>() && mergedNav != null -> Combined(
                mergedIntents,
                mergedNav
            ) as SideEffectResult<I, N>
            mergedIntents != emptyFlow<Any>() -> NewIntents(mergedIntents) as SideEffectResult<I, N>
            mergedNav != null -> Navigation(mergedNav) as SideEffectResult<I, N>
            else -> NoOp
        }
    }

    /** Indicates that the side effect completed without producing any further action. */
    data object NoOp : SideEffectResult<Nothing, Nothing>()

    /** Indicates that the side effect produced a single new intent to be processed. */
    data class NewIntent<I>(val intent: I) : SideEffectResult<I, Nothing>()

    /** Indicates that the side effect produced a stream of new intents to be processed over time. */
    data class NewIntents<I>(val intents: Flow<I>) : SideEffectResult<I, Nothing>()

    /**
     * Indicates that the side effect triggered a navigation event.
     * The [event] has the screen's navigation type (on Android, `NavigationEvent`) and is interpreted by a
     * platform-specific navigation handler, which keeps this core library platform-agnostic.
     */
    data class Navigation<N>(val event: N) : SideEffectResult<Nothing, N>()

    /**
     * A combination of multiple intent streams and/or a navigation event.
     * Usually created via the `plus` operator on other [SideEffectResult]s.
     */
    data class Combined<I, N>(val intents: Flow<I>? = null, val navigation: N? = null) : SideEffectResult<I, N>()
}

/**
 * Creates a [SideEffect] that performs a one-shot async operation and may return a single new [I]ntent.
 * This is the most common type of side effect for simple request-response patterns.
 *
 * @param block A suspendable lambda that receives the current state and the triggering intent.
 *              If it returns a non-null [I], it will be dispatched as a [SideEffectResult.NewIntent].
 *              If it returns `null`, it becomes a [SideEffectResult.NoOp].
 */
fun <S, I> sideEffect(block: suspend (state: S, intent: I) -> I?): SideEffect<S, I, Nothing> =
    SideEffect { state, intent ->
        block(state, intent)?.let { SideEffectResult.NewIntent(intent = it) } ?: SideEffectResult.NoOp
    }

/**
 * Like [sideEffect], for one intent subtype [T]: the [block] receives the intent typed, without an `is` check or
 * cast. For example `sideEffect<FormUiState, FormIntent.Load, FormIntent> { _, intent -> load(intent.id) }`.
 *
 * @param block Returns the next intent to dispatch, or `null` for [SideEffectResult.NoOp].
 */
@JvmName("intentSideEffect")
fun <S, T, I> sideEffect(block: suspend (state: S, intent: T) -> I?): IntentSideEffect<S, T, I, Nothing> =
    IntentSideEffect { state, intent ->
        block(state, intent)?.let { SideEffectResult.NewIntent(intent = it) } ?: SideEffectResult.NoOp
    }

/**
 * A default [SideEffect] that does nothing and produces a [SideEffectResult.NoOp].
 * Useful for defaults or for intents that require no asynchronous work.
 */
fun <S, I> noOpSideEffect(): SideEffect<S, I, Nothing> = SideEffect { _, _ -> SideEffectResult.NoOp }

/**
 * Creates a [SideEffect] that starts an observable stream of work and can emit multiple new intents
 * over time. This is ideal for subscribing to data sources that change, like a WebSocket,
 * a database query, or sensor data.
 *
 * @param block A lambda that receives the current state and returns a [Flow] of intents.
 * @return A [SideEffect] that wraps the provided flow.
 */
fun <S, I> observableSideEffect(block: (state: S) -> Flow<I>): SideEffect<S, I, Nothing> =
    SideEffect { state, _ ->
        SideEffectResult.NewIntents(intents = block(state))
    }
