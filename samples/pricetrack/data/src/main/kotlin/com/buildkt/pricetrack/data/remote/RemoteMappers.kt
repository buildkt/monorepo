package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.PriceDto
import com.buildkt.pricetrack.api.ProductDto
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.api.SupermarketDto
import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceEntity
import com.buildkt.pricetrack.data.local.ProductEntity
import com.buildkt.pricetrack.data.local.SupermarketEntity
import com.buildkt.pricetrack.domain.Session

/** Maps the API contract (`:samples:pricetrack:api-contract`) to Room entities and domain models. */

fun SessionDto.toSession(): Session = Session(
    accessToken = accessToken,
    refreshToken = refreshToken,
    userId = user.id,
    email = user.email,
    expiresAt = expiresAt,
)

fun ProductDto.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    helperText = helperText,
    barcode = barcode,
    brand = brand,
    imagePath = imagePath,
    updatedAtMillis = updatedAtMillis,
    pendingSyncState = PendingSyncState.SYNCED,
    isDeleted = false,
)

fun PriceDto.toEntity(): PriceEntity = PriceEntity(
    id = id,
    productId = productId,
    supermarketId = supermarketId,
    amountCents = amountCents,
    recordedAtMillis = recordedAtMillis,
    updatedAtMillis = updatedAtMillis,
    pendingSyncState = PendingSyncState.SYNCED,
    isDeleted = false,
)

fun SupermarketDto.toEntity(): SupermarketEntity = SupermarketEntity(
    id = id,
    name = name,
    logoUri = logoUri,
    mapsLink = mapsLink,
    userId = ownerId,
    updatedAtMillis = updatedAtMillis,
    pendingSyncState = PendingSyncState.SYNCED,
    isDeleted = false,
)
