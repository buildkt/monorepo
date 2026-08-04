package com.buildkt.pricetrack.data.local.price

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.buildkt.pricetrack.data.local.product.ProductEntity
import com.buildkt.pricetrack.data.local.supermarket.SupermarketEntity
import com.buildkt.pricetrack.domain.ProductPrice

@Entity(
    tableName = "product_prices",
    foreignKeys = [
        ForeignKey(
            entity = ProductEntity::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = SupermarketEntity::class,
            parentColumns = ["id"],
            childColumns = ["supermarketId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index("productId"),
        Index("supermarketId"),
    ],
)
data class PriceEntity(
    @PrimaryKey val id: String,
    val productId: String,
    val supermarketId: String,
    val amountCents: Long,
    val recordedAtMillis: Long,
) {
    fun toDomain(): ProductPrice = ProductPrice(
        id = id,
        productId = productId,
        supermarketId = supermarketId,
        amountCents = amountCents,
        recordedAtMillis = recordedAtMillis,
    )
}

fun ProductPrice.toEntity(): PriceEntity = PriceEntity(
    id = id,
    productId = productId,
    supermarketId = supermarketId,
    amountCents = amountCents,
    recordedAtMillis = recordedAtMillis,
)
