package com.buildkt.electronics.data.local

import androidx.room.Entity
import com.buildkt.electronics.domain.Favorite

@Entity(tableName = "favorites", primaryKeys = ["userId", "productId"])
data class FavoriteEntity(
    val userId: String,
    val productId: String,
    val addedAtMillis: Long,
) {
    fun toDomain(): Favorite = Favorite(
        productId = productId,
        userId = userId,
        addedAtMillis = addedAtMillis,
    )
}

fun Favorite.toEntity(): FavoriteEntity = FavoriteEntity(
    userId = userId,
    productId = productId,
    addedAtMillis = addedAtMillis,
)
