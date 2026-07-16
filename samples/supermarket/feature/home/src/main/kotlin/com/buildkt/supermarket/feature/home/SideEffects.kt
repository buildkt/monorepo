package com.buildkt.supermarket.feature.home

import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.repository.ProductRepository
import com.buildkt.supermarket.domain.repository.PromotionRepository
import com.buildkt.supermarket.domain.repository.UserRepository
import kotlinx.coroutines.flow.firstOrNull

fun loadHomeContent(
    userRepository: UserRepository,
    promotionRepository: PromotionRepository,
    productRepository: ProductRepository,
) = sideEffect<HomeUiState, HomeIntent> { _, _ ->
    try {
        val user = userRepository.getCurrentUser().firstOrNull()
        val weekendDeals = promotionRepository.getWeekendDeals()
        val dailyOffers = productRepository.getOnSale().map { ProductUiModel.from(it) }
        val featured = productRepository.getFeatured().map { ProductUiModel.from(it) }

        HomeIntent.LoadResult.Success(
            userName = user?.displayName,
            weekendDeals = weekendDeals,
            dailyOffers = dailyOffers,
            featuredProducts = featured,
        )
    } catch (e: Exception) {
        HomeIntent.LoadResult.Failure(
            message = e.message ?: "Failed to load home content"
        )
    }
}
