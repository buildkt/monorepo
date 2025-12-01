package com.fabrik.feature.product.presentation.detail

import androidx.compose.runtime.Immutable
import com.fabrik.feature.product.domain.Product

@Immutable
data class ProductDetailUiState(
    val product: Product? = null,
    val isLoading: Boolean = true,
)
