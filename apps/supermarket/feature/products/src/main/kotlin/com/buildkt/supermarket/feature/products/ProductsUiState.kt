package com.buildkt.supermarket.feature.products

import androidx.compose.runtime.Immutable
import com.buildkt.supermarket.domain.Product
import com.buildkt.supermarket.domain.ProductCategory

@Immutable
data class ProductsUiState(
    val isLoading: Boolean = true,
    val products: List<ProductListItem> = emptyList(),
    val categories: List<CategoryChip> = emptyList(),
    val selectedCategory: ProductCategory? = null,
    val searchQuery: String = "",
    val cartItemCount: Int = 0,
    val error: String? = null,
    val selectedProduct: ProductDetail? = null,
    val addToCartQuantity: Int = 1,
)

@Immutable
data class ProductListItem(
    val id: String,
    val title: String,
    val imageUrl: String,
    val price: String,
    val originalPrice: String?,
    val discountBadge: String?,
) {
    companion object {
        fun from(product: Product): ProductListItem = ProductListItem(
            id = product.id,
            title = product.title,
            imageUrl = product.imageUrl,
            price = "$${String.format("%.2f", product.price)}",
            originalPrice = product.originalPrice?.let { "$${String.format("%.2f", it)}" },
            discountBadge = product.discountPercentage?.let { "-$it%" },
        )
    }
}

@Immutable
data class ProductDetail(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val price: String,
    val originalPrice: String?,
    val discountBadge: String?,
    val nutritionInfo: String?,
    val unit: String,
    val product: Product,
) {
    companion object {
        fun from(product: Product): ProductDetail = ProductDetail(
            id = product.id,
            title = product.title,
            description = product.description,
            imageUrl = product.imageUrl,
            price = "$${String.format("%.2f", product.price)}",
            originalPrice = product.originalPrice?.let { "$${String.format("%.2f", it)}" },
            discountBadge = product.discountPercentage?.let { "-$it%" },
            nutritionInfo = product.nutritionInfo,
            unit = product.unit,
            product = product,
        )
    }
}

@Immutable
data class CategoryChip(
    val category: ProductCategory,
    val displayName: String,
    val isSelected: Boolean,
)
