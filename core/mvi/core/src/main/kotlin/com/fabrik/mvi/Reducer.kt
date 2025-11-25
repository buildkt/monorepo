package com.fabrik.mvi

/**
 * The Reducer is the brain of the MVI pattern, responsible for processing incoming [I]ntents
 * and evolving the current screen [S]tate.
 *
 * The Reducer takes the current state `S` and an incoming `I`ntent, and returns a new
 * state `S`. It must be free of side effects (e.g., no API calls, database access,
 * or logging) to ensure predictable state transitions.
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
