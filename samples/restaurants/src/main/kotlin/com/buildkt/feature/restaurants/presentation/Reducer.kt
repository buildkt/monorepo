package com.buildkt.feature.restaurants.presentation

import com.buildkt.mvi.Reducer

class RestaurantsReducer : Reducer<RestaurantsUiState, RestaurantsIntent>() {

    override fun RestaurantsUiState.reduce(intent: RestaurantsIntent) = when (intent) {
        is RestaurantsIntent.PaneLaunched -> this
        is RestaurantsIntent.LoadRestaurants -> copy(restaurants = intent.restaurants)
        is RestaurantsIntent.RestaurantSelected -> this
    }
}
