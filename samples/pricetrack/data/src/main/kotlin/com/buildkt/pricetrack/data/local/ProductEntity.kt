package com.buildkt.pricetrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.pricetrack.domain.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val helperText: String?,
) {
    fun toDomain(): Product = Product(
        id = id,
        name = name,
        helperText = helperText,
    )
}

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    helperText = helperText,
)
