package com.buildkt.pricetrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.pricetrack.domain.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val nameDutch: String?,
    val nameLocal: String?,
) {
    fun toDomain(): Product = Product(
        id = id,
        nameDutch = nameDutch,
        nameLocal = nameLocal,
    )
}

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    nameDutch = nameDutch,
    nameLocal = nameLocal,
)
