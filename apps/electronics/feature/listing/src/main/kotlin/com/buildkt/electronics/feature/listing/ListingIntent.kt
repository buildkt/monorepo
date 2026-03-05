package com.buildkt.electronics.feature.listing

import com.buildkt.electronics.domain.ProductCategory
import com.buildkt.mvi.TriggersSideEffect

sealed interface ListingIntent {

    @TriggersSideEffect
    data object PaneLaunched : ListingIntent

    data class SearchQueryChanged(val query: String) : ListingIntent

    data object SearchActivated : ListingIntent

    data object SearchDeactivated : ListingIntent

    data class CategorySelected(val category: ProductCategory?) : ListingIntent

    data class SortOptionSelected(val option: SortOption) : ListingIntent

    @TriggersSideEffect
    data class FavoriteToggled(val productId: String) : ListingIntent

    @TriggersSideEffect
    data class ProductClicked(val productId: String) : ListingIntent

    @TriggersSideEffect
    data class BuyClicked(val productId: String) : ListingIntent

    @TriggersSideEffect
    data object CreatePublicationTabClicked : ListingIntent

    @TriggersSideEffect
    data object ProfileTabClicked : ListingIntent

    sealed interface LoadResult : ListingIntent {
        data class Success(val products: List<ProductUiModel>) : LoadResult
        data class Failure(val message: String) : LoadResult
    }

    data class FavoriteToggleResult(val productId: String, val isFavorite: Boolean) : ListingIntent
}
