package com.buildkt.supermarket.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.supermarket.domain.Promotion
import com.buildkt.supermarket.domain.PromotionType

@Entity(tableName = "promotions")
data class PromotionEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val imageUrl: String,
    val discountPercentage: Int?,
    val validFrom: Long,
    val validUntil: Long,
    val productIds: List<String>?,
    val promotionType: PromotionType,
) {
    fun toDomain(): Promotion = Promotion(
        id = id,
        title = title,
        description = description,
        imageUrl = imageUrl,
        discountPercentage = discountPercentage,
        validFrom = validFrom,
        validUntil = validUntil,
        productIds = productIds,
        promotionType = promotionType,
    )
}

fun Promotion.toEntity(): PromotionEntity = PromotionEntity(
    id = id,
    title = title,
    description = description,
    imageUrl = imageUrl,
    discountPercentage = discountPercentage,
    validFrom = validFrom,
    validUntil = validUntil,
    productIds = productIds,
    promotionType = promotionType,
)
