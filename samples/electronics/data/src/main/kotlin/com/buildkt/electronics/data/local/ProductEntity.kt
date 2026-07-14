package com.buildkt.electronics.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.electronics.domain.Product
import com.buildkt.electronics.domain.ProductCategory

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
    val category: String,
    val sellerId: String,
    val createdAtMillis: Long,
) {
    fun toDomain(): Product = Product(
        id = id,
        name = name,
        description = description,
        price = price,
        imageUrl = imageUrl,
        category = ProductCategory.valueOf(category),
        sellerId = sellerId,
        createdAtMillis = createdAtMillis,
    )
}

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    description = description,
    price = price,
    imageUrl = imageUrl,
    category = category.name,
    sellerId = sellerId,
    createdAtMillis = createdAtMillis,
)
