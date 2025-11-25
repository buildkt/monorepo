package com.fabrik.mvi

/**
 * The Reducer is the brain of the MVI pattern, responsible for processing incoming [I]ntents
 * and evolving the current screen [S]tate.
 *
 * It enforces a clear separation of concerns by splitting its work into two distinct steps:
 * 1.  **State Reduction (`reduce`):** A pure function that calculates the new state based on the current
 *     state and an intent. It must not perform any I/O or other side effects.
 * 2.  **Side Effect Triggering (`sideEffect`):** Determines if a given intent should trigger
 *     any asynchronous work (like an API call), returning a [SideEffect] to be executed.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 */
abstract class Reducer<S, I> {

    /**
     * A pure function that defines how the screen state evolves in response to an intent.
     * As an extension function on the state [S], it allows for concise and readable logic.
     *
     * This function MUST NOT perform any asynchronous operations, I/O, or other side effects.
     *
     * @param intent The intent to process.
     * @return The new, updated state [S].
     */
    abstract fun S.reduce(intent: I): S
}
