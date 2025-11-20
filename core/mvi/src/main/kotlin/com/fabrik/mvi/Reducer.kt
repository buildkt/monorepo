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
     * The main entry point for the reducer. It orchestrates the state reduction and side effect
     * determination, bundling the results into a [ReducerResult]. This function is typically called
     * by the ViewModel.
     *
     * @param state The current state of the screen.
     * @param intent The intent to be processed.
     * @return A [ReducerResult] containing the newly calculated state and an optional [SideEffect].
     */
    fun reduce(state: S, intent: I): ReducerResult<S, I> {
        val result = state.reduce(intent)
        val sideEffect = sideEffect(state, intent)

        return ReducerResult(
            state = result,
            sideEffect = sideEffect
        )
    }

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

    /**
     * Determines which [SideEffect], if any, should be executed in response to an intent.
     * This function allows the reducer to trigger asynchronous work without executing it directly,
     * maintaining the purity of the state reduction logic.
     *
     * @param state The current state of the screen.
     * @param intent The intent being processed.
     * @return A [SideEffect] instance to be executed, or `null` if no side effect is needed.
     */
    abstract fun sideEffect(state: S, intent: I): SideEffect<S, I>?
}

/**
 * A data class that encapsulates the complete result of a reduction operation.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 * @property state The new state calculated by the reducer.
 * @property sideEffect The optional side effect to be executed.
 */
data class ReducerResult<S, I>(
    val state: S,
    val sideEffect: SideEffect<S, I>? = null,
)
