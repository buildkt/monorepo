package com.fabrik.feature.restaurants

sealed interface RestaurantsIntent {

    object LoadRestaurants : RestaurantsIntent

    data class RestaurantSelected(val restaurantId: String) : RestaurantsIntent
}

