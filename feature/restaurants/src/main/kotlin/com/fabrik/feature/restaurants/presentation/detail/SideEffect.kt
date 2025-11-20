package com.fabrik.feature.restaurants.presentation.detail

import com.fabrik.feature.restaurants.domain.RestaurantRepository
import com.fabrik.mvi.OneShotSideEffect

fun loadPaginatedMenus(repository: RestaurantRepository) = OneShotSideEffect<RestaurantDetailUiState, RestaurantDetailIntent> { _, intent ->
    intent as RestaurantDetailIntent.PaneLaunched
    val menus = repository.getRestaurantMenus(restaurantId = intent.restaurantId)

    RestaurantDetailIntent.MenusLoaded(menus)
}

fun loadRestaurantInfo(repository: RestaurantRepository) = OneShotSideEffect<RestaurantDetailUiState, RestaurantDetailIntent> { _, intent ->
    intent as RestaurantDetailIntent.PaneLaunched
    val restaurantInfo = repository.getRestaurantInfo(restaurantId = intent.restaurantId)

    RestaurantDetailIntent.RestaurantInfoLoaded(info = restaurantInfo)
}