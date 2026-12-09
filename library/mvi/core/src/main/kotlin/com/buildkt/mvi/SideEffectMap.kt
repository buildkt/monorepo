package com.buildkt.mvi

/**
 * A mapping that associates a given [I]ntent with its corresponding [SideEffect].
 *
 * This functional interface acts as a central registry for all side effects within a single
 * presentation component. It decouples the intent-dispatching logic from the asynchronous
 * implementation details.
 *
 * In most applications using BuildKt MVI, the implementation of this interface is
 * **automatically generated** by the KSP annotation processor based on the `@MviScreen`
 * or `@MviSideEffects` annotations.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 * @param N The type of the screen's navigation events.
 */
fun interface SideEffectMap<S, I, out N> {
    /**
     * Given an [intent], returns the corresponding [SideEffect] to be executed, or `null` if
     * no side effect is mapped to this intent.
     */
    operator fun get(intent: I): SideEffect<S, I, N>?
}
