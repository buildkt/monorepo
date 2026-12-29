package com.buildkt.pricetrack.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.pricetrack.domain.Supermarket

@Entity(tableName = "supermarkets")
data class SupermarketEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logoUri: String,
    val mapsLink: String,
    val userId: String?,
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val pendingSyncState: PendingSyncState = PendingSyncState.SYNCED,
    val isDeleted: Boolean = false,
) {
    fun toDomain(): Supermarket = Supermarket(
        id = id,
        name = name,
        logoUri = logoUri,
        mapsLink = mapsLink,
        isCustom = userId != null,
    )
}

fun Supermarket.toEntity(
    userId: String? = null,
    updatedAtMillis: Long = System.currentTimeMillis(),
    pendingSyncState: PendingSyncState = PendingSyncState.SYNCED,
    isDeleted: Boolean = false,
): SupermarketEntity = SupermarketEntity(
    id = id,
    name = name,
    logoUri = logoUri,
    mapsLink = mapsLink,
    userId = userId,
    updatedAtMillis = updatedAtMillis,
    pendingSyncState = pendingSyncState,
    isDeleted = isDeleted,
)
