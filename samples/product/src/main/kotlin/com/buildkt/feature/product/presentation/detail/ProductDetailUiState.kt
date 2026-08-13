package com.buildkt.feature.product.presentation.detail

import androidx.compose.runtime.Immutable
import com.buildkt.feature.product.domain.Product

@Immutable
data class ProductDetailUiState(
    val product: Product? = null,
    val isLoading: Boolean = true,
    val snackbarMessage: String? = null,
)
