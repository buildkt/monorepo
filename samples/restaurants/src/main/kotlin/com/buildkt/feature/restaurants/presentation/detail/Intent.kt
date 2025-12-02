package com.buildkt.feature.restaurants.presentation.detail

import androidx.paging.PagingData
import com.buildkt.feature.restaurants.domain.MenuItem
import com.buildkt.feature.restaurants.domain.RestaurantInfo
import com.buildkt.mvi.WithSideEffect
import kotlinx.coroutines.flow.Flow

sealed interface RestaurantDetailIntent {
    @WithSideEffect
    data class PaneLaunched(val restaurantId: String) : RestaurantDetailIntent
    @WithSideEffect
    data object BackClicked : RestaurantDetailIntent
    @WithSideEffect
    data class RestaurantInfoLoaded(val info: RestaurantInfo) : RestaurantDetailIntent
    @WithSideEffect
    data class MenusLoaded(val menus: Flow<PagingData<MenuItem>>) : RestaurantDetailIntent
    @WithSideEffect
    data class MenuItemSelected(val menuItemId: String) : RestaurantDetailIntent
}
