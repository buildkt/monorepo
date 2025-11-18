package com.fabrik.feature.restaurants

import androidx.paging.Pager
import androidx.paging.PagingConfig
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffect

class RestaurantsReducer(
    private val sideEffects: RestaurantsSideEffects
) : Reducer<RestaurantsUiState, RestaurantsIntent>() {

    override fun RestaurantsUiState.reduce(intent: RestaurantsIntent): RestaurantsUiState {
        return when (intent) {
            RestaurantsIntent.LoadRestaurants -> {
                val pager = Pager(
                    config = PagingConfig(pageSize = 20, enablePlaceholders = false),
                    pagingSourceFactory = { FakeRestaurantPagingSource() }
                )
                copy(restaurants = pager.flow)
            }
            is RestaurantsIntent.RestaurantSelected -> this
        }
    }

    override fun sideEffect(state: RestaurantsUiState, intent: RestaurantsIntent): SideEffect<RestaurantsUiState, RestaurantsIntent>? {
        return when (intent) {
            is RestaurantsIntent.RestaurantSelected -> sideEffects.onRestaurantClicked
            else -> null
        }
    }
}
