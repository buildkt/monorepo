package com.fabrik.feature.restaurants.detail

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

data class RestaurantHeaderInfo(
    val name: String = "",
    val rating: String = "",
    val reviewCount: String = "",
    val deliveryInfo: String = "",
    val minOrderValue: String = "",
    val heroImageUrls: List<String> = emptyList(),
)

data class MenuItem(
    val id: String,
    val name: String,
    val description: String,
    val price: String,
    val originalPrice: String? = null,
    val imageUrl: String,
    val tags: List<String> = emptyList(),
)

data class RestaurantDetailUiState(
    val isLoading: Boolean = true,
    val restaurantInfo: RestaurantHeaderInfo = RestaurantHeaderInfo(),
    val menuItems: Flow<PagingData<MenuItem>> = emptyFlow(),
)
