package com.fabrik.feature.restaurants.presentation

import com.fabrik.feature.restaurants.domain.RestaurantRepository
import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.SideEffects
import com.fabrik.mvi.sideEffect
import com.fabrik.mvi.noOpSideEffect

fun loadPaginatedRestaurants(repository: RestaurantRepository) = sideEffect<RestaurantsUiState, RestaurantsIntent> { _, _ ->
    val restaurants = repository.getRestaurants()

    RestaurantsIntent.LoadRestaurants(restaurants)
}
