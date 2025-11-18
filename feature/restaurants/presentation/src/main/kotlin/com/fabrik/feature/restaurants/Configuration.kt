package com.fabrik.feature.restaurants

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class RestaurantsConfiguration(
    val route: String,
    val sideEffects: RestaurantsSideEffects,
)

data class RestaurantsSideEffects(
    val onRestaurantClicked: SideEffect<RestaurantsUiState, RestaurantsIntent> = NoOpSideEffect(),
)
