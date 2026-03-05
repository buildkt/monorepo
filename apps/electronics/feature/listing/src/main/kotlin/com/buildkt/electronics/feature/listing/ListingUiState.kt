package com.buildkt.electronics.feature.listing

import androidx.compose.runtime.Immutable
import com.buildkt.electronics.domain.ProductCategory

@Immutable
data class ListingUiState(
    val isLoading: Boolean = true,
    val products: List<ProductUiModel> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: ProductCategory? = null,
    val sortOption: SortOption = SortOption.NEWEST,
    val error: String? = null,
    val isSearchActive: Boolean = false,
) {
    val filteredProducts: List<ProductUiModel>
        get() {
            var result = products

            if (searchQuery.isNotBlank()) {
                result = result.filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                        it.description.contains(searchQuery, ignoreCase = true)
                }
            }

            selectedCategory?.let { category ->
                result = result.filter { it.category == category }
            }

            result = when (sortOption) {
                SortOption.PRICE_LOW_TO_HIGH -> result.sortedBy { it.price }
                SortOption.PRICE_HIGH_TO_LOW -> result.sortedByDescending { it.price }
                SortOption.NAME_A_TO_Z -> result.sortedBy { it.name }
                SortOption.NAME_Z_TO_A -> result.sortedByDescending { it.name }
                SortOption.NEWEST -> result.sortedByDescending { it.createdAtMillis }
            }

            return result
        }
}

data class ProductUiModel(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val formattedPrice: String,
    val imageUrl: String,
    val category: ProductCategory,
    val isFavorite: Boolean,
    val createdAtMillis: Long,
)

enum class SortOption(val displayName: String) {
    NEWEST("Newest"),
    PRICE_LOW_TO_HIGH("Price: Low to High"),
    PRICE_HIGH_TO_LOW("Price: High to Low"),
    NAME_A_TO_Z("Name: A to Z"),
    NAME_Z_TO_A("Name: Z to A"),
}
