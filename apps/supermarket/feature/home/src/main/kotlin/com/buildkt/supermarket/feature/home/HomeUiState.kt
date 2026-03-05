package com.buildkt.supermarket.feature.home

import androidx.compose.runtime.Immutable
import com.buildkt.supermarket.domain.Product
import com.buildkt.supermarket.domain.Promotion

@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val userName: String? = null,
    val weekendDeals: List<Promotion> = emptyList(),
    val dailyOffers: List<ProductUiModel> = emptyList(),
    val featuredProducts: List<ProductUiModel> = emptyList(),
    val error: String? = null,
)

@Immutable
data class ProductUiModel(
    val id: String,
    val title: String,
    val imageUrl: String,
    val price: String,
    val originalPrice: String?,
    val discountBadge: String?,
) {
    companion object {
        fun from(product: Product): ProductUiModel = ProductUiModel(
            id = product.id,
            title = product.title,
            imageUrl = product.imageUrl,
            price = "$${String.format("%.2f", product.price)}",
            originalPrice = product.originalPrice?.let { "$${String.format("%.2f", it)}" },
            discountBadge = product.discountPercentage?.let { "-$it%" },
        )
    }
}
