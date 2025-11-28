package com.fabrik.feature.product.data.remote

import com.fabrik.feature.product.domain.Product
import java.math.BigDecimal

data class ProductDto(
    val id: Long,
    val name: String,
    val description: String,
    val price: Double,
    val imageUrl: String,
)

fun ProductDto.toDomain(): Product {
    return Product(
        id = this.id,
        name = this.name,
        description = this.description,
        price = BigDecimal.valueOf(this.price),
        imageUrl = this.imageUrl,
    )
}
