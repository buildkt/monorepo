package com.buildkt.pricetrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.pricetrack.domain.Product
import java.math.BigDecimal

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val helperText: String?,
    val barcode: String? = null,
    val brand: String? = null,
    val imagePath: String? = null,
) {
    fun toDomain(sincePrice: BigDecimal? = null, imageUrl: String? = null): Product = Product(
        id = id,
        name = name,
        helperText = helperText,
        barcode = barcode,
        brand = brand,
        sincePrice = sincePrice,
        imageUrl = imageUrl,
        imagePath = imagePath,
    )
}

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    helperText = helperText,
    imagePath = imagePath,
)

data class ProductWithMinPrice(
    val id: String,
    val name: String,
    val helperText: String?,
    val minPriceCents: Long?,
    val imagePath: String? = null,
) {
    fun toDomain(imageUrl: String? = null): Product = Product(
        id = id,
        name = name,
        helperText = helperText,
        sincePrice = minPriceCents?.let { BigDecimal.valueOf(it).movePointLeft(2) },
        imageUrl = imageUrl,
        imagePath = imagePath,
    )
}
