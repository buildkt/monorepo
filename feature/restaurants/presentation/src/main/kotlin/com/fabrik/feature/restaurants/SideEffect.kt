package com.fabrik.feature.restaurants

import com.fabrik.mvi.SideEffect

val NoOpSideEffect = SideEffect<RestaurantsUiState, RestaurantsIntent> { null }

// A fake PagingSource for demonstration purposes.
// This would typically be in your data layer.
class FakeRestaurantPagingSource : androidx.paging.PagingSource<Int, RestaurantListItem>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, RestaurantListItem> {
        val currentPage = params.key ?: 1
        kotlinx.coroutines.delay(1500) // Simulate network delay
        return try {
            val restaurants = (1..params.loadSize).map {
                val id = (currentPage - 1) * params.loadSize + it
                RestaurantListItem(
                    id = id.toString(),
                    name = "Restaurant #$id",
                    imageUrl = "https://picsum.photos/seed/$id/400/200",
                    deliveryFee = "€1.99",
                    rating = "4.${id % 10}",
                    deliveryTime = "${10 + (id % 20)} min"
                )
            }
            LoadResult.Page(
                data = restaurants,
                prevKey = if (currentPage == 1) null else currentPage - 1,
                nextKey = currentPage + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: androidx.paging.PagingState<Int, RestaurantListItem>): Int? {
        return state.anchorPosition
    }
}
