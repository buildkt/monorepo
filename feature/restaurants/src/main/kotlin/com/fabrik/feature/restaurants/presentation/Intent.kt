package com.fabrik.feature.restaurants.presentation

import androidx.paging.PagingData
import com.fabrik.feature.restaurants.domain.RestaurantInfo
import com.fabrik.mvi.WithSideEffect
import kotlinx.coroutines.flow.Flow

sealed interface RestaurantsIntent {
    @WithSideEffect
    data object PaneLaunched : RestaurantsIntent
    @WithSideEffect
    class LoadRestaurants(val restaurants: Flow<PagingData<RestaurantInfo>>) : RestaurantsIntent
    @WithSideEffect
    data class RestaurantSelected(val restaurantId: String) : RestaurantsIntent
}

