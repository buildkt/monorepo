package com.buildkt.mvi.android

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavController
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

/**
 * Represents a discrete navigation action triggered from within the MVI business logic.
 *
 * Unlike state changes, navigation is a "one-shot" side effect. These events are emitted by
 * the `ViewModel` and collected in the UI layer (typically using `CollectNavigationEvents`)
 * to be executed by the `NavController`.
 */
sealed interface NavigationEvent {
    /**
     * Navigates to a specific route string.
     *
     * @param route The destination route.
     * @param popUpToRoute Optional route to pop up to before navigating.
     * @param inclusive Whether the `popUpToRoute` itself should be popped.
     */
    data class To(
        val route: String,
        val popUpToRoute: String? = null,
        val inclusive: Boolean = false
    ) : NavigationEvent

    /** Pops the current screen from the back stack. */
    data object PopBack : NavigationEvent

    /**
     * Pops the back stack up to a specific destination.
     *
     * @param route The destination to pop to.
     * @param inclusive Whether the destination itself should also be popped.
     */
    data class PopUpTo(val route: String, val inclusive: Boolean = false) : NavigationEvent

    /**
     * Pops the current screen and returns a result to the previous destination.
     *
     * @param T The type of the result.
     * @param key The unique key used to retrieve the result via `SavedStateHandle`.
     * @param result The value to be returned.
     */
    data class PopBackWithResult<T>(val key: String, val result: T) : NavigationEvent
}

/**
 * A Composable helper that observes navigation events from the [ViewModel] and
 * executes them using the provided [NavController].
 *
 * This function should be called within your screen's Composable (the `@MviScreen` pane)
 * to ensure that business-logic-driven navigation is handled correctly and safely
 * according to the Composable's lifecycle.
 */
@Composable
fun <S, I : Any> CollectNavigationEvents(viewModel: ViewModel<S, I>, navController: NavController) {
    LaunchedEffect(viewModel, navController) {
        viewModel.navigationEvents
            .onEach { navEvent -> navController.navigate(navEvent = navEvent) }
            .launchIn(scope = this)
    }
}

/**
 * A private extension function that translates a [NavigationEvent] into a specific
 * [NavController] method call.
 *
 * By being private, it encapsulates the implementation details of how each abstract event
 * is mapped to the concrete Jetpack Navigation API.
 */
private fun NavController.navigate(navEvent: NavigationEvent) {
    when (navEvent) {
        is NavigationEvent.To -> navigate(route = navEvent.route) {
            navEvent.popUpToRoute?.let { popUpTo(it) { inclusive = navEvent.inclusive } }
        }

        is NavigationEvent.PopBack -> popBackStack()
        is NavigationEvent.PopUpTo -> popBackStack(navEvent.route, navEvent.inclusive)
        is NavigationEvent.PopBackWithResult<*> -> {
            // Set the result on the SavedStateHandle of the previous back stack entry.
            previousBackStackEntry?.savedStateHandle?.set(navEvent.key, navEvent.result)
            popBackStack()
        }
    }
}
