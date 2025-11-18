package com.fabrik.feature.restaurants.detail

sealed interface RestaurantDetailIntent {
    data class LoadRestaurantInfo(val restaurantId: String) : RestaurantDetailIntent
    data class AddToCartClicked(val menuItemId: String) : RestaurantDetailIntent
    data class MenuItemClicked(val menuItemId: String) : RestaurantDetailIntent
    object BackClicked : RestaurantDetailIntent
    object SearchClicked : RestaurantDetailIntent
}
