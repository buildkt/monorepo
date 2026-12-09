package com.buildkt.mvi.android

import com.buildkt.mvi.IntentSideEffect
import com.buildkt.mvi.SideEffectResult

/**
 * Creates a side effect that emits a fixed [NavigationEvent], such as popping the back stack.
 *
 * It fits any intent's entry of the navigation DSL's `sideEffects { }` block; the state and intent types are inferred
 * from it:
 * ```kotlin
 * sideEffects {
 *     navigateBack = navigateToEvent(event = NavigationEvent.PopBack)
 * }
 * ```
 *
 * @param S The screen's `UiState` type.
 * @param T The intent subtype this side effect handles.
 * @param event The navigation event to emit.
 */
fun <S, T> navigateToEvent(event: NavigationEvent): IntentSideEffect<S, T, Nothing, NavigationEvent> =
    IntentSideEffect { _, _ -> SideEffectResult.Navigation(event = event) }

/**
 * Creates a side effect that builds its [NavigationEvent] from the state and the intent, for when the whole
 * navigation action, not just the route, depends on them. The intent arrives typed to the DSL entry's subtype:
 * ```kotlin
 * sideEffects {
 *     deleteResultSuccess = navigateToEvent { _, intent ->
 *         NavigationEvent.PopBackWithResult(key = "deleted", result = intent.productId)
 *     }
 * }
 * ```
 *
 * @param S The screen's `UiState` type.
 * @param T The intent subtype this side effect handles.
 * @param event Returns the navigation event to emit.
 */
fun <S, T> navigateToEvent(
    event: (state: S, intent: T) -> NavigationEvent,
): IntentSideEffect<S, T, Nothing, NavigationEvent> =
    IntentSideEffect { state, intent -> SideEffectResult.Navigation(event = event(state, intent)) }

/**
 * Creates a side effect that navigates to the route built from the state and the intent. The intent arrives typed to
 * the DSL entry's subtype:
 * ```kotlin
 * sideEffects {
 *     productSelected = navigateToRoute { _, intent -> ProductDetailRoute(productId = intent.productId) }
 * }
 * ```
 *
 * @param S The screen's `UiState` type.
 * @param T The intent subtype this side effect handles.
 * @param route Returns the destination: a `@Serializable` route object, such as a generated `<Screen>Route`.
 */
fun <S, T> navigateToRoute(
    route: (state: S, intent: T) -> Any,
): IntentSideEffect<S, T, Nothing, NavigationEvent> =
    IntentSideEffect { state, intent ->
        SideEffectResult.Navigation(event = NavigationEvent.To(route = route(state, intent)))
    }
