package com.fabrik.feature.restaurants.detail

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.fabrik.mvi.Reducer
import com.fabrik.mvi.SideEffect
import kotlinx.coroutines.delay

class RestaurantDetailReducer(
    private val sideEffects: RestaurantDetailSideEffects,
) : Reducer<RestaurantDetailUiState, RestaurantDetailIntent>() {

    override fun RestaurantDetailUiState.reduce(intent: RestaurantDetailIntent): RestaurantDetailUiState {
        return when (intent) {
            is RestaurantDetailIntent.LoadRestaurantInfo -> {
                val pager = Pager(
                    config = PagingConfig(pageSize = 10, enablePlaceholders = false),
                    pagingSourceFactory = { FakeMenuPagingSource() }
                )
                // This is a simplified example. In a real app, you'd fetch this from a repository.
                val headerInfo = RestaurantHeaderInfo(
                    name = "Gochu Gang | Korean Fried Chicken",
                    rating = "3.3",
                    reviewCount = "100+",
                    deliveryInfo = "€0 Delivery Fee • Uber One • 1.9 km",
                    minOrderValue = "Min. order value for this store is €19.95",
                    heroImageUrls = listOf("url1", "url2", "url3", "url4") // Placeholder URLs
                )

                copy(
                    isLoading = false,
                    restaurantInfo = headerInfo,
                    menuItems = pager.flow
                )
            }
            else -> this
        }
    }

    override fun sideEffect(state: RestaurantDetailUiState, intent: RestaurantDetailIntent): SideEffect<RestaurantDetailUiState, RestaurantDetailIntent>? {
        return when (intent) {
            is RestaurantDetailIntent.AddToCartClicked -> sideEffects.onAddToCartClicked
            is RestaurantDetailIntent.MenuItemClicked -> sideEffects.onMenuItemClicked
            RestaurantDetailIntent.BackClicked -> sideEffects.onBackClicked
            RestaurantDetailIntent.SearchClicked -> sideEffects.onSearchClicked
            else -> null
        }
    }
}


// A fake PagingSource for demonstration purposes. This would typically be in your data layer.
class FakeMenuPagingSource : PagingSource<Int, MenuItem>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MenuItem> {
        delay(1000) // Simulate network latency
        return try {
            val items = listOf(
                MenuItem("1", "Fried mandu veggies", "Delicious crispy Korean dumplings with a vegetable filling. 6 pieces.", "€4.96", "€6.20", "url", listOf("20% OFF")),
                MenuItem("2", "(Veg) Gochu NoChicken Coleslaw Bun", "Discover the flavors of Korea. Featuring a veggie NoChicken burger, gochujang may...", "€11.92", "€14.90", "url", listOf("(Veg)", "20% OFF")),
                MenuItem("3", "(Veg) Kimchi NoChicken Cheese Bun", "A crispy veggie NoChicken burger coated in your choice of coating, gochujang may...", "€13.44", "€16.80", "url", listOf("(Veg)", "20% OFF")),
                MenuItem("4", "Mochi Mango (2pc)", "Delicious rice dough filled with flavoured ice cream.", "€4.90", null, "url"),
                MenuItem("5", "Crunchy Sweet Potato Wedges", "Sweet potato wedges in a crunchy coating", "€4.95", null, "url")
            )
            LoadResult.Page(data = items, prevKey = null, nextKey = null) // Simplified: no actual pagination
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, MenuItem>): Int? = null
}
