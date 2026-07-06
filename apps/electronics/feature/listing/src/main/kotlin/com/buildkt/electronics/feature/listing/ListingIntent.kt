package com.buildkt.electronics.feature.listing

import com.buildkt.electronics.domain.ProductCategory
sealed interface ListingIntent {
    data object PaneLaunched : ListingIntent

    data class SearchQueryChanged(val query: String) : ListingIntent

    data object SearchActivated : ListingIntent

    data object SearchDeactivated : ListingIntent

    data class CategorySelected(val category: ProductCategory?) : ListingIntent

    data class SortOptionSelected(val option: SortOption) : ListingIntent
    data class FavoriteToggled(val productId: String) : ListingIntent
    data class ProductClicked(val productId: String) : ListingIntent
    data class BuyClicked(val productId: String) : ListingIntent
    data object CreatePublicationTabClicked : ListingIntent
    data object ProfileTabClicked : ListingIntent

    sealed interface LoadResult : ListingIntent {
        data class Success(val products: List<ProductUiModel>) : LoadResult
        data class Failure(val message: String) : LoadResult
    }

    data class FavoriteToggleResult(val productId: String, val isFavorite: Boolean) : ListingIntent
}
