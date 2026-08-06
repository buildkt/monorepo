package com.buildkt.pricetrack.data.local.product

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.pricetrack.domain.Product
import java.math.BigDecimal

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val helperText: String?,
) {
    fun toDomain(sincePrice: BigDecimal? = null): Product = Product(
        id = id,
        name = name,
        helperText = helperText,
        sincePrice = sincePrice,
    )
}

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    helperText = helperText,
)

data class ProductWithMinPrice(
    val id: String,
    val name: String,
    val helperText: String?,
    val minPriceCents: Long?,
) {
    fun toDomain(): Product = Product(
        id = id,
        name = name,
        helperText = helperText,
        sincePrice = minPriceCents?.let { BigDecimal.valueOf(it).movePointLeft(2) }
    )
}
