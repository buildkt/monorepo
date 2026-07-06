package com.buildkt.electronics.feature.detail

sealed interface DetailIntent {
    data class PaneLaunched(val productId: String) : DetailIntent
    data object BackClicked : DetailIntent
    data object FavoriteToggled : DetailIntent
    data object BuyClicked : DetailIntent
    data object ContactSellerClicked : DetailIntent

    sealed interface LoadResult : DetailIntent {
        data class Success(val product: ProductDetailUiModel) : LoadResult
        data class Failure(val message: String) : LoadResult
    }

    data class FavoriteToggleResult(val isFavorite: Boolean) : DetailIntent
}
