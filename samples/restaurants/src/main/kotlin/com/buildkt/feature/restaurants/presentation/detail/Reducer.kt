package com.buildkt.feature.restaurants.presentation.detail

import com.buildkt.mvi.Reducer

class RestaurantDetailReducer : Reducer<RestaurantDetailUiState, RestaurantDetailIntent>() {

    override fun RestaurantDetailUiState.reduce(intent: RestaurantDetailIntent) = when (intent) {
        is RestaurantDetailIntent.PaneLaunched -> this
        is RestaurantDetailIntent.BackClicked -> this
        is RestaurantDetailIntent.RestaurantInfoLoaded -> copy(restaurantInfo = intent.info, isRestaurantInfoLoading = false)
        is RestaurantDetailIntent.MenuItemSelected -> this
        is RestaurantDetailIntent.MenusLoaded -> copy(menuItems = intent.menus, isMenuItemsLoading = false)
    }
}
