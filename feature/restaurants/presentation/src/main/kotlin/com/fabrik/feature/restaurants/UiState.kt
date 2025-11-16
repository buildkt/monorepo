package com.fabrik.feature.restaurants

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class RestaurantsUiState(
    val restaurants: Flow<PagingData<RestaurantListItem>> = emptyFlow()
)

data class RestaurantListItem(
    val id: String,
    val name: String,
    val imageUrl: String,
    val deliveryFee: String,
    val rating: String,
    val deliveryTime: String,
)
