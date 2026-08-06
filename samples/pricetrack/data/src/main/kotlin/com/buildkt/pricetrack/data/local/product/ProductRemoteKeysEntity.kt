package com.buildkt.pricetrack.data.local.product

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "product_remote_keys")
data class ProductRemoteKeysEntity(
    @PrimaryKey val productId: String,
    val prevKey: Int?,
    val nextKey: Int?,
)
