package com.buildkt.electronics.feature.listing

import com.buildkt.mvi.Reducer

val ListingReducer: Reducer<ListingUiState, ListingIntent> = Reducer { state, intent ->
    when (intent) {
        ListingIntent.PaneLaunched -> state.copy(isLoading = true)

        is ListingIntent.SearchQueryChanged -> state.copy(searchQuery = intent.query)

        ListingIntent.SearchActivated -> state.copy(isSearchActive = true)

        ListingIntent.SearchDeactivated -> state.copy(
            isSearchActive = false,
            searchQuery = "",
        )

        is ListingIntent.CategorySelected -> state.copy(selectedCategory = intent.category)

        is ListingIntent.SortOptionSelected -> state.copy(sortOption = intent.option)

        is ListingIntent.FavoriteToggled -> state

        is ListingIntent.ProductClicked -> state

        is ListingIntent.BuyClicked -> state

        ListingIntent.CreatePublicationTabClicked -> state

        ListingIntent.ProfileTabClicked -> state

        is ListingIntent.LoadResult.Success -> state.copy(
            isLoading = false,
            products = intent.products,
            error = null,
        )

        is ListingIntent.LoadResult.Failure -> state.copy(
            isLoading = false,
            error = intent.message,
        )

        is ListingIntent.FavoriteToggleResult -> state.copy(
            products = state.products.map { product ->
                if (product.id == intent.productId) {
                    product.copy(isFavorite = intent.isFavorite)
                } else {
                    product
                }
            }
        )
    }
}
