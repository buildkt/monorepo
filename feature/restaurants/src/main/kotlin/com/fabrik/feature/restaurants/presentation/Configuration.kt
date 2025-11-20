package com.fabrik.feature.restaurants.presentation

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class RestaurantsConfiguration(
    val route: String,
    val sideEffects: RestaurantsSideEffects,
)

data class RestaurantsSideEffects(
    val loadRestaurants: SideEffect<RestaurantsUiState, RestaurantsIntent> = noOpSideEffect(),
    val restaurantSelected: SideEffect<RestaurantsUiState, RestaurantsIntent> = noOpSideEffect(),
)
