package com.buildkt.pricetrack.data.local

import androidx.room.Entity
import androidx.room.Fts4

@Fts4(contentEntity = ProductEntity::class)
@Entity(tableName = "products_fts")
data class ProductFtsEntity(
    val name: String,
    val helperText: String?,
    val brand: String?,
)
