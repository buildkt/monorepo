package com.buildkt.mvi.android

import androidx.navigation.NavController

/**
 * A sealed interface representing the concrete navigation actions that can be triggered from
 * within the MVI architecture on the Android platform.
 *
 * These events are emitted by the [ViewModel] and collected by a UI-level coordinator, which
 * translates them into actual `NavController` calls.
 */
sealed interface NavigationEvent {
    /** Represents a navigation action to a specific route string. */
    data class Route(
        val route: String,
    ) : NavigationEvent

    /** Represents a navigation action to pop the current back stack entry. */
    object PopBack : NavigationEvent

    /**
     * Represents a navigation action that pops the back stack and returns a result
     * to the previous screen.
     * @param T The type of the result being passed back.
     * @param key The key to associate with the result in the previous screen's `SavedStateHandle`.
     * @param result The value to be returned.
     */
    data class PopBackWithResult<T>(
        val key: String,
        val result: T,
    ) : NavigationEvent
}

/**
 * An extension function on [ViewModel] that collects [NavigationEvent]s from the `navigationEvents`
 * flow and executes them using the provided [NavController].
 *
 * This function acts as the bridge between the MVI's navigation desires and the Android
 * framework's navigation implementation. It should be called from a lifecycle-aware
 * coroutine scope in the UI layer (e.g., inside a `LaunchedEffect`).
 *
 * @param navController The `NavController` instance that will perform the navigation actions.
 */
suspend fun <S, I : Any> ViewModel<S, I>.collectNavEventsAndNavigate(navController: NavController) {
    navigationEvents.collect { navEvent -> navController.navigate(navEvent = navEvent) }
}

/**
 * A private extension function that translates a [NavigationEvent] into a specific
 * [NavController] method call.
 *
 * By being private, it encapsulates the implementation details of how each abstract event
 * is mapped to the concrete Jetpack Navigation API.
 */
private fun NavController.navigate(navEvent: NavigationEvent) =
    when (navEvent) {
        is NavigationEvent.Route -> navigate(route = navEvent.route)
        is NavigationEvent.PopBack -> popBackStack()
        is NavigationEvent.PopBackWithResult<*> -> {
            // Set the result on the SavedStateHandle of the previous back stack entry.
            previousBackStackEntry?.savedStateHandle?.set(navEvent.key, navEvent.result)
            popBackStack()
        }
    }
