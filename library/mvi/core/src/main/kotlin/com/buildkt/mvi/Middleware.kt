package com.buildkt.mvi

/**
 * A Middleware allows for observing and reacting to events within the MVI loop.
 * It is a powerful mechanism for handling cross-cutting concerns like logging, analytics,
 * or crash reporting without cluttering the core business logic of Reducers and SideEffects.
 *
 * ### Lifecycle and Execution:
 * - Each function in the middleware corresponds to a specific point in the MVI loop.
 * - Middlewares are executed in the order they are provided to the `StateHolder`.
 * - All middleware functions are `suspend` functions.
 * - [onIntent] and [onStateReduced] run on the holder's intent queue, one intent at a time and in order. A slow
 *   implementation delays the reduction of later intents.
 * - [onSideEffect] and [onSideEffectResult] run in the side effect's own coroutine, so calls for different intents
 *   may interleave.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 */
abstract class Middleware<S, I> {
    /**
     * Called at the very beginning of the `onIntent` process, before the reducer or any
     * side effects are invoked.
     *
     * @param intent The intent that was just dispatched from the UI.
     */
    open suspend fun onIntent(intent: I) {}

    /**
     * Called immediately after the [Reducer] has produced a new state, but before the
     * new state is published to the `uiState` flow.
     *
     * @param newState The new state produced by the [Reducer].
     * @param intent The original intent that triggered the reduction.
     */
    open suspend fun onStateReduced(
        newState: S,
        intent: I,
    ) {}

    /**
     * Called right before a [SideEffect] is invoked.
     *
     * @param sideEffect The side effect that is about to be executed.
     * @param intent The original intent that triggered this side effect.
     */
    open suspend fun onSideEffect(
        sideEffect: SideEffect<S, I, *>,
        intent: I,
    ) {}

    /**
     * Called immediately after a [SideEffect] has completed its execution.
     *
     * @param result The [SideEffectResult] returned by the side effect.
     * @param intent The original intent that triggered the side effect.
     */
    open suspend fun onSideEffectResult(
        result: SideEffectResult<I, *>,
        intent: I,
    ) {}

    /**
     * Called when a [SideEffect] throws an exception it didn't catch itself, before any [SideEffectErrorHandler]
     * decides what happens next. Observing only: use it for logging or crash reporting. Never called for
     * cancellation.
     *
     * @param error The exception the side effect threw.
     * @param intent The intent that triggered the side effect.
     */
    open suspend fun onSideEffectError(
        error: Throwable,
        intent: I,
    ) {}
}

/**
 * An optional interface for middlewares that require asynchronous initialization.
 *
 * If a middleware needs to perform setup work (e.g., loading history from disk or
 * connecting to a debugger service) that is suspendable, it should implement this interface.
 * The [DefaultStateHolder] will call [initialize] once after construction.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 */
interface InitializableMiddleware<S, I> {
    /**
     * Called once by the [StateHolder] after its creation.
     *
     * @param state The initial state of the [StateHolder].
     */
    suspend fun initialize(state: S)
}
