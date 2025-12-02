package com.buildkt.mvi

/**
 * A factory responsible for creating a specific [SideEffect] in response to a given intent.
 *
 * This interface acts as a central handler or router for all side effects within a single
 * presentation component (e.g., a ViewModel). It decouples the intent-triggering logic from the
 * execution of the side effect itself.
 *
 * By implementing this interface, you create a mapping between an `Intent` and the corresponding
 * asynchronous operation that needs to be performed. If no side effect is associated with a
 * given intent, this handler should return `null`.
 *
 * @param S The type of the screen's state.
 * @param I The type of the screen's intents.
 */
interface SideEffectHandler<S, I> {
    operator fun get(intent: I): SideEffect<S, I>?
}
