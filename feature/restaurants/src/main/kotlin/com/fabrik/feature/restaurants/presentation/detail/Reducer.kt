package com.fabrik.feature.restaurants.presentation.detail

import com.fabrik.mvi.Reducer
import com.fabrik.mvi.parallelSideEffect

class RestaurantDetailReducer(private val sideEffects: RestaurantDetailSideEffects) : Reducer<RestaurantDetailUiState, RestaurantDetailIntent>() {

    override fun RestaurantDetailUiState.reduce(intent: RestaurantDetailIntent) = when (intent) {
        is RestaurantDetailIntent.PaneLaunched -> this
        is RestaurantDetailIntent.BackClicked -> this
        is RestaurantDetailIntent.RestaurantInfoLoaded -> copy(restaurantInfo = intent.info, isRestaurantInfoLoading = false)
        is RestaurantDetailIntent.MenuItemSelected -> this
        is RestaurantDetailIntent.MenusLoaded -> copy(menuItems = intent.menus, isMenuItemsLoading = false)
    }

    override fun sideEffect(state: RestaurantDetailUiState, intent: RestaurantDetailIntent) = when (intent) {
        is RestaurantDetailIntent.PaneLaunched -> parallelSideEffect(sideEffects.loadMenus, sideEffects.loadRestaurantInfo)
        is RestaurantDetailIntent.BackClicked -> sideEffects.onBackClicked
        is RestaurantDetailIntent.RestaurantInfoLoaded -> null
        is RestaurantDetailIntent.MenusLoaded -> null
        is RestaurantDetailIntent.MenuItemSelected -> sideEffects.onMenuItemSelected
    }
}
