package com.fabrik.feature.restaurants.presentation

import com.fabrik.feature.restaurants.domain.RestaurantRepository
import com.fabrik.mvi.intentSideEffect

fun loadPaginatedRestaurants(repository: RestaurantRepository) = intentSideEffect<RestaurantsUiState, RestaurantsIntent> { _, _ ->
    val restaurants = repository.getRestaurants()

    RestaurantsIntent.LoadRestaurants(restaurants)
}
