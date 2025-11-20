package com.fabrik.feature.restaurants.presentation

import com.fabrik.mvi.Reducer

class RestaurantsReducer(
    private val sideEffects: RestaurantsSideEffects
) : Reducer<RestaurantsUiState, RestaurantsIntent>() {

    override fun RestaurantsUiState.reduce(intent: RestaurantsIntent) = when (intent) {
        is RestaurantsIntent.PaneLaunched -> this
        is RestaurantsIntent.LoadRestaurants -> copy(restaurants = intent.restaurants)
        is RestaurantsIntent.RestaurantSelected -> this
    }

    override fun sideEffect(state: RestaurantsUiState, intent: RestaurantsIntent) = when (intent) {
        is RestaurantsIntent.PaneLaunched -> sideEffects.loadRestaurants
        is RestaurantsIntent.LoadRestaurants -> null
        is RestaurantsIntent.RestaurantSelected -> sideEffects.restaurantSelected
    }
}
