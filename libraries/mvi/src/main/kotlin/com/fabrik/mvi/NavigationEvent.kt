package com.fabrik.mvi

sealed interface NavigationEvent {

    data class Route(val route: String) : NavigationEvent

    object Pop : NavigationEvent
}
