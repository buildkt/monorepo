package com.fabrik.feature.restaurants.detail

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class RestaurantDetailConfiguration(
    // The route will include a placeholder for the restaurant ID, e.g., "restaurant_detail/{restaurantId}"
    val route: String,
    val sideEffects: RestaurantDetailSideEffects,
)

data class RestaurantDetailSideEffects(
    val onBackClicked: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = NoOpSideEffect(),
    val onSearchClicked: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = NoOpSideEffect(),
    val onAddToCartClicked: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = NoOpSideEffect(),
    val onMenuItemClicked: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = NoOpSideEffect(),
)
