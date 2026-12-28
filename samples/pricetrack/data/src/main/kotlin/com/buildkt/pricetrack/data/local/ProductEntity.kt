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
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val pendingSyncState: PendingSyncState = PendingSyncState.SYNCED,
    val isDeleted: Boolean = false,
    /** Picked here and not uploaded yet: its name in [PendingImages]. Replaces [imagePath] once it is. */
    val pendingImage: String? = null,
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

fun Product.toEntity(
    updatedAtMillis: Long = System.currentTimeMillis(),
    pendingSyncState: PendingSyncState = PendingSyncState.SYNCED,
    isDeleted: Boolean = false,
): ProductEntity = ProductEntity(
    id = id,
    name = name,
    helperText = helperText,
    barcode = barcode,
    brand = brand,
    imagePath = imagePath,
    updatedAtMillis = updatedAtMillis,
    pendingSyncState = pendingSyncState,
    isDeleted = isDeleted,
)

data class ProductWithMinPrice(
    val id: String,
    val name: String,
    val helperText: String?,
    val minPriceCents: Long?,
    val imagePath: String? = null,
    val pendingImage: String? = null,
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
