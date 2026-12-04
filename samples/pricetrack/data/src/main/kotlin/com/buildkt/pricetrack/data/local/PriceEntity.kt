package com.buildkt.pricetrack.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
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
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val pendingSyncState: PendingSyncState = PendingSyncState.SYNCED,
    val isDeleted: Boolean = false,
) {
    fun toDomain(): ProductPrice = ProductPrice(
        id = id,
        productId = productId,
        supermarketId = supermarketId,
        amountCents = amountCents,
        recordedAtMillis = recordedAtMillis,
    )
}

fun ProductPrice.toEntity(
    updatedAtMillis: Long = System.currentTimeMillis(),
    pendingSyncState: PendingSyncState = PendingSyncState.SYNCED,
    isDeleted: Boolean = false,
): PriceEntity = PriceEntity(
    id = id,
    productId = productId,
    supermarketId = supermarketId,
    amountCents = amountCents,
    recordedAtMillis = recordedAtMillis,
    updatedAtMillis = updatedAtMillis,
    pendingSyncState = pendingSyncState,
    isDeleted = isDeleted,
)
