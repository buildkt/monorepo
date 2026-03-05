package com.buildkt.electronics.domain

data class Product(
    val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: ProductCategory,
    val sellerId: String,
    val createdAtMillis: Long,
)

enum class ProductCategory(val displayName: String) {
    TV("TVs"),
    LAPTOP("Laptops"),
    PHONE("Phones"),
    TABLET("Tablets"),
    AUDIO("Audio"),
    GAMING("Gaming"),
    ACCESSORIES("Accessories"),
}
