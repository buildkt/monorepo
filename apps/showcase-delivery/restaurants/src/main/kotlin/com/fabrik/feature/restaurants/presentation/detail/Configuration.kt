package com.fabrik.feature.restaurants.presentation.detail

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.NoOpSideEffect
import com.fabrik.mvi.PopBackSideEffect
import com.fabrik.mvi.SideEffect

@GenerateConfigurationDsl
data class RestaurantDetailConfiguration(
    // The route will include a placeholder for the restaurant ID, e.g., "restaurant_detail/{restaurantId}"
    val route: String,
    val sideEffects: RestaurantDetailSideEffects,
)

data class RestaurantDetailSideEffects(
    val onBackClicked: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = PopBackSideEffect(),
    val loadRestaurantInfo: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = NoOpSideEffect(),
    val loadMenus: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = NoOpSideEffect(),
    val onMenuItemSelected: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = NoOpSideEffect(),
)
