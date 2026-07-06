package com.buildkt.supermarket.feature.home

import com.buildkt.supermarket.domain.Promotion

sealed interface HomeIntent {
    data object PaneLaunched : HomeIntent
    data object Refresh : HomeIntent
    data class ProductClicked(val productId: String) : HomeIntent
    data class PromotionClicked(val promotion: Promotion) : HomeIntent
    data class SeeAllClicked(val section: HomeSection) : HomeIntent

    sealed interface LoadResult : HomeIntent {
        data class Success(
            val userName: String?,
            val weekendDeals: List<Promotion>,
            val dailyOffers: List<ProductUiModel>,
            val featuredProducts: List<ProductUiModel>,
        ) : LoadResult

        data class Failure(val message: String) : LoadResult
    }
}

enum class HomeSection {
    WEEKEND_DEALS,
    DAILY_OFFERS,
    FEATURED,
}
