package com.buildkt.electronics.feature.detail

import androidx.compose.runtime.Immutable
import com.buildkt.electronics.domain.ProductCategory

@Immutable
data class DetailUiState(
    val isLoading: Boolean = true,
    val product: ProductDetailUiModel? = null,
    val error: String? = null,
)

data class ProductDetailUiModel(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val formattedPrice: String,
    val imageUrl: String,
    val category: ProductCategory,
    val categoryDisplayName: String,
    val sellerName: String,
    val isFavorite: Boolean,
)
