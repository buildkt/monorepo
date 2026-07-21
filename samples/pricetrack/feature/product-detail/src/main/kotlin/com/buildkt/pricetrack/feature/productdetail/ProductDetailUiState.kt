package com.buildkt.pricetrack.feature.productdetail

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product

@Immutable
data class ProductDetailUiState(
    val product: Product? = null,
    val prices: List<PriceWithSupermarket> = emptyList(),
    val isLoading: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null,
)
