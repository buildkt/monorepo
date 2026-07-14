package com.buildkt.pricetrack.feature.productlist

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.Product

@Immutable
data class ProductListUiState(
    val products: List<Product> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
)
