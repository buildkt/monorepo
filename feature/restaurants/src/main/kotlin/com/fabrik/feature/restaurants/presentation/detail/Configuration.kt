package com.fabrik.feature.restaurants.presentation.detail

import com.fabrik.config.GenerateConfigurationDsl
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect

@GenerateConfigurationDsl
data class RestaurantDetailConfiguration(
    // The route will include a placeholder for the restaurant ID, e.g., "restaurant_detail/{restaurantId}"
    val route: String,
    val sideEffects: RestaurantDetailSideEffects,
)

data class RestaurantDetailSideEffects(
    val onBackClicked: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = navigationSideEffect(event = NavigationEvent.PopBack),
    val loadRestaurantInfo: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = noOpSideEffect(),
    val loadMenus: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = noOpSideEffect(),
    val onMenuItemSelected: SideEffect<RestaurantDetailUiState, RestaurantDetailIntent> = noOpSideEffect(),
)
