package com.fabrik.feature.restaurants.detail

import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> { null }
