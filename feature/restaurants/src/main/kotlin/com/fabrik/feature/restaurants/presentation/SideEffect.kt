package com.fabrik.feature.restaurants.presentation

import com.fabrik.feature.restaurants.domain.RestaurantRepository
import com.fabrik.mvi.sideEffect

fun loadPaginatedRestaurants(repository: RestaurantRepository) = sideEffect<RestaurantsUiState, RestaurantsIntent> { _, _ ->
    val restaurants = repository.getRestaurants()

    RestaurantsIntent.LoadRestaurants(restaurants)
}
