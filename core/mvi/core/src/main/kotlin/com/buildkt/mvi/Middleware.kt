package com.buildkt.mvi

/**
 * A Middleware allows for observing and reacting to events within the MVI loop.
 * It is a powerful mechanism for handling cross-cutting concerns like logging, analytics,
 * or crash reporting without cluttering the core business logic of Reducers and SideEffects.
 *
 * Each function in the middleware corresponds to a specific point in the ViewModel's `onIntent` loop.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 */
interface Middleware<S, I> {
    /**
     * Called at the very beginning of the `onIntent` function.
     *
     * @param intent The intent that was just dispatched.
     */
    suspend fun onIntent(intent: I) {}

    /**
     * Called immediately after the reducer has produced a new state.
     *
     * @param newState The state produced by the reducer.
     * @param intent The original intent that led to this state change.
     */
    suspend fun onStateReduced(
        newState: S,
        intent: I,
    ) {}

    /**
     * Called right before a side effect is executed.
     *
     * @param sideEffect The side effect that is about to be executed.
     * @param intent The original intent that triggered this side effect.
     */
    suspend fun onSideEffect(
        sideEffect: SideEffect<S, I>,
        intent: I,
    ) {}
}
