package com.fabrik.mvi

import androidx.navigation.NavController

sealed interface NavigationEvent {

    data class Route(val route: String) : NavigationEvent

    object PopBack : NavigationEvent

    data class PopWithResult<T>(val key: String, val result: T) : NavigationEvent
}

suspend fun <S, I: Any> ViewModel<S,I>.collectNavEventsAndNavigate(navController: NavController) {
    navigationEvents.collect { navEvent -> navController.navigate(navEvent = navEvent) }
}

private fun NavController.navigate(navEvent: NavigationEvent) = when (navEvent) {
    is NavigationEvent.Route -> navigate(route = navEvent.route)
    is NavigationEvent.PopBack -> popBackStack()
    is NavigationEvent.PopWithResult<*> -> {
        previousBackStackEntry?.savedStateHandle?.set(navEvent.key, navEvent.result)
        popBackStack()
    }
}