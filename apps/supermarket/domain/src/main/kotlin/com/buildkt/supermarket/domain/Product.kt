package com.buildkt.supermarket.domain

data class Product(
    val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val price: Double,
    val originalPrice: Double?,
    val category: ProductCategory,
    val isAvailable: Boolean,
    val nutritionInfo: String?,
    val unit: String,
) {
    val isOnSale: Boolean get() = originalPrice != null && originalPrice > price

    val discountPercentage: Int?
        get() = originalPrice?.let {
            ((it - price) / it * 100).toInt()
        }
}

enum class ProductCategory(val displayName: String) {
    FRUITS("Fruits"),
    VEGETABLES("Vegetables"),
    DAIRY("Dairy"),
    MEAT("Meat & Poultry"),
    SEAFOOD("Seafood"),
    BAKERY("Bakery"),
    BEVERAGES("Beverages"),
    SNACKS("Snacks"),
    FROZEN("Frozen Foods"),
    PANTRY("Pantry"),
    HOUSEHOLD("Household"),
    PERSONAL_CARE("Personal Care"),
}
