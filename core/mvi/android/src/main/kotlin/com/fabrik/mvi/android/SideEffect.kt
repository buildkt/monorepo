package com.fabrik.mvi.android

import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.SideEffectResult

/**
 * Creates a [SideEffect] that triggers a navigation event to a specific route.
 *
 * This builder is a type-safe convenience function that wraps the route string in a
 * [NavigationEvent.Route] and then inside a [SideEffectResult.Navigation].
 * The route can be built dynamically using the current state and the triggering intent.
 *
 * @param block A lambda that constructs the navigation route string.
 */
fun <S, I> navigationSideEffect(block: (state: S, intent: I) -> String): SideEffect<S, I> = SideEffect { state, intent ->
    SideEffectResult.Navigation(NavigationEvent.Route(route = block(state, intent)))
}

/**
 * Creates a [SideEffect] that triggers a specific, non-route-based [NavigationEvent].
 *
 * This is the preferred way to handle events like popping the back stack or returning a result,
 * as it is more declarative and type-safe than constructing route strings manually.
 *
 * @param event The direct [NavigationEvent] to be emitted (e.g., `NavigationEvent.PopBack`).
 */
fun <S, I> navigationSideEffect(event: NavigationEvent): SideEffect<S, I> = SideEffect { _, _ ->
    SideEffectResult.Navigation(event = event)
}
