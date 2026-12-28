package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.PriceDto
import com.buildkt.pricetrack.api.PriceUpsertDto
import com.buildkt.pricetrack.api.ProductDto
import com.buildkt.pricetrack.api.ProductUpsertDto
import com.buildkt.pricetrack.api.SessionDto
import com.buildkt.pricetrack.api.SupermarketDto
import com.buildkt.pricetrack.api.SupermarketUpsertDto
import com.buildkt.pricetrack.api.SyncEntity
import com.buildkt.pricetrack.api.SyncOperationDto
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

fun ProductEntity.toSyncOperation(): SyncOperationDto = SyncOperationDto(
    entity = SyncEntity.PRODUCT,
    id = id,
    updatedAtMillis = updatedAtMillis,
    isDelete = pendingSyncState == PendingSyncState.PENDING_DELETE,
    product = ProductUpsertDto(name, helperText, barcode, brand, imagePath),
)

fun SupermarketEntity.toSyncOperation(): SyncOperationDto = SyncOperationDto(
    entity = SyncEntity.SUPERMARKET,
    id = id,
    updatedAtMillis = updatedAtMillis,
    isDelete = pendingSyncState == PendingSyncState.PENDING_DELETE,
    supermarket = SupermarketUpsertDto(name, logoUri, mapsLink),
)

fun PriceEntity.toSyncOperation(): SyncOperationDto = SyncOperationDto(
    entity = SyncEntity.PRICE,
    id = id,
    updatedAtMillis = updatedAtMillis,
    isDelete = pendingSyncState == PendingSyncState.PENDING_DELETE,
    price = PriceUpsertDto(productId, supermarketId, amountCents, recordedAtMillis),
)
