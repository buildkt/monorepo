package com.fabrik.feature.restaurants.presentation.detail

import com.fabrik.feature.restaurants.domain.RestaurantRepository
import com.fabrik.mvi.SideEffect
import com.fabrik.mvi.SideEffects
import com.fabrik.mvi.android.NavigationEvent
import com.fabrik.mvi.android.navigationSideEffect
import com.fabrik.mvi.sideEffect
import com.fabrik.mvi.noOpSideEffect
import com.fabrik.mvi.parallelSideEffect

fun loadPaginatedMenus(repository: RestaurantRepository) = sideEffect<RestaurantDetailUiState, RestaurantDetailIntent> { _, intent ->
    intent as RestaurantDetailIntent.PaneLaunched
    val menus = repository.getRestaurantMenus(restaurantId = intent.restaurantId)

    RestaurantDetailIntent.MenusLoaded(menus)
}

fun loadRestaurantInfo(repository: RestaurantRepository) = sideEffect<RestaurantDetailUiState, RestaurantDetailIntent> { _, intent ->
    intent as RestaurantDetailIntent.PaneLaunched
    val restaurantInfo = repository.getRestaurantInfo(restaurantId = intent.restaurantId)

    RestaurantDetailIntent.RestaurantInfoLoaded(info = restaurantInfo)
}