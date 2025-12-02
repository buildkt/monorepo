package com.buildkt.mvi.android

import com.buildkt.mvi.SideEffect
import com.buildkt.mvi.SideEffectResult

/**
 * Creates a [SideEffect] that triggers a specific, non-route-based [NavigationEvent].
 *
 * This is the preferred way to handle events like popping the back stack or returning a result,
 * as it is more declarative and type-safe than constructing route strings manually.
 *
 * @param event The direct [NavigationEvent] to be emitted (e.g., `NavigationEvent.PopBack`).
 */
fun <S, I> navigationSideEffect(event: NavigationEvent): SideEffect<S, I> =
    SideEffect { _, _ ->
        SideEffectResult.Navigation(event = event)
    }

/**
 * Creates a [SideEffect] that dynamically creates a [NavigationEvent] from the state and intent.
 *
 * This is an advanced use case for when the entire navigation event itself needs to be
 * constructed dynamically, not just the route string.
 *
 * @param S The screen's `UiState` type.
 * @param I The screen's `Intent` type.
 * @param block A lambda that receives the current state and intent and must return a [NavigationEvent].
 * @return A [SideEffect] that emits the dynamically created [NavigationEvent].
 * @see eventToRoute
 * @see staticEvent
 */
fun <S, I> navigationSideEffect(block: (state: S, intent: I) -> NavigationEvent): SideEffect<S, I> =
    SideEffect { state, intent ->
        SideEffectResult.Navigation(event = block(state, intent))
    }

/**
 * Creates a [SideEffect] that triggers a navigation event to a specific route.
 *
 * This builder is a type-safe convenience function that wraps the route string in a
 * [NavigationEvent.Route] and then inside a [SideEffectResult.Navigation].
 * The route can be built dynamically using the current state and the triggering intent.
 *
 * @param block A lambda that constructs the navigation route string.
 */
fun <S, I> routeNavigationSideEffect(block: (state: S, intent: I) -> String): SideEffect<S, I> =
    SideEffect { state, intent ->
        SideEffectResult.Navigation(event = NavigationEvent.Route(route = block(state, intent)))
    }
