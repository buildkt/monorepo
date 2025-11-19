package com.fabrik.feature.restaurants.presentation

import com.fabrik.feature.restaurants.domain.RestaurantRepository
import com.fabrik.mvi.OneShotSideEffect

fun loadPaginatedRestaurants(repository: RestaurantRepository) = OneShotSideEffect<RestaurantsUiState, RestaurantsIntent> { _, _ ->
    val restaurants = repository.getRestaurants()

    RestaurantsIntent.LoadRestaurants(restaurants)
}
