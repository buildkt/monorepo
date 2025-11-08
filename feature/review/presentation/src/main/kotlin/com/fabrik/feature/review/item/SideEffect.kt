package com.fabrik.feature.review.item

import com.fabrik.mvi.NavigationSideEffect
import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<ReviewItemUiState, ReviewItemIntent> { null }

fun NavigationTo(route: String) = NavigationSideEffect<ReviewItemUiState, ReviewItemIntent>(route = route)