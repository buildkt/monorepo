package com.buildkt.supermarket.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.supermarket.domain.Product
import com.buildkt.supermarket.domain.ProductCategory

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val price: Double,
    val originalPrice: Double?,
    val category: ProductCategory,
    val isAvailable: Boolean,
    val nutritionInfo: String?,
    val unit: String,
    val isFeatured: Boolean = false,
) {
    fun toDomain(): Product = Product(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl,
        price = price,
        originalPrice = originalPrice,
        category = category,
        isAvailable = isAvailable,
        nutritionInfo = nutritionInfo,
        unit = unit,
    )
}

fun Product.toEntity(isFeatured: Boolean = false): ProductEntity = ProductEntity(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    price = price,
    originalPrice = originalPrice,
    category = category,
    isAvailable = isAvailable,
    nutritionInfo = nutritionInfo,
    unit = unit,
    isFeatured = isFeatured,
)
