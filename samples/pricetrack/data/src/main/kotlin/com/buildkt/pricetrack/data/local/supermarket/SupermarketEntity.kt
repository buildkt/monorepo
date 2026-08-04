package com.buildkt.pricetrack.data.local.supermarket

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.buildkt.pricetrack.domain.Supermarket

@Entity(tableName = "supermarkets")
data class SupermarketEntity(
    @PrimaryKey val id: String,
    val name: String,
    val logoUri: String,
    val mapsLink: String,
) {
    fun toDomain(): Supermarket = Supermarket(
        id = id,
        name = name,
        logoUri = logoUri,
        mapsLink = mapsLink,
    )
}

fun Supermarket.toEntity(): SupermarketEntity = SupermarketEntity(
    id = id,
    name = name,
    logoUri = logoUri,
    mapsLink = mapsLink,
)
