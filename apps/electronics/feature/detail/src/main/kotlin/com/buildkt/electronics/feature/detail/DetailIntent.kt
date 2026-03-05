package com.buildkt.electronics.feature.detail

import com.buildkt.mvi.TriggersSideEffect

sealed interface DetailIntent {

    @TriggersSideEffect
    data class PaneLaunched(val productId: String) : DetailIntent

    @TriggersSideEffect
    data object BackClicked : DetailIntent

    @TriggersSideEffect
    data object FavoriteToggled : DetailIntent

    @TriggersSideEffect
    data object BuyClicked : DetailIntent

    @TriggersSideEffect
    data object ContactSellerClicked : DetailIntent

    sealed interface LoadResult : DetailIntent {
        data class Success(val product: ProductDetailUiModel) : LoadResult
        data class Failure(val message: String) : LoadResult
    }

    data class FavoriteToggleResult(val isFavorite: Boolean) : DetailIntent
}
