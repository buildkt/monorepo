package com.buildkt.supermarket.feature.home

import com.buildkt.mvi.sideEffect
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.supermarket.domain.repository.ProductRepository
import com.buildkt.supermarket.domain.repository.PromotionRepository
import com.buildkt.supermarket.domain.repository.UserRepository
import kotlinx.coroutines.flow.firstOrNull
import javax.inject.Inject

@MviSideEffects(uiState = HomeUiState::class)
class HomeSideEffects @Inject constructor(
    private val userRepository: UserRepository,
    private val promotionRepository: PromotionRepository,
    private val productRepository: ProductRepository,
) : HomeSideEffectMap {

    override val paneLaunched = loadHomeContent()

    override val refresh = loadHomeContent()

    override val productClicked = navigateToRoute { _, intent ->
        if (intent is HomeIntent.ProductClicked) "supermarket/products" else null
    }

    override val seeAllClicked = navigateToRoute { _, _ -> "supermarket/products" }

    private fun loadHomeContent() = sideEffect<HomeUiState, HomeIntent> { _, _ ->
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
}
