package com.buildkt.pricetrack.api

import kotlinx.serialization.Serializable

/** What a [SyncOperationDto] writes to. */
@Serializable
enum class SyncEntity { PRODUCT, SUPERMARKET, PRICE }

/** What the server did with a [SyncOperationDto]. */
@Serializable
enum class SyncOutcome {
    /** Written. */
    APPLIED,

    /** Not written: the server has a newer edit. */
    STALE,

    /** Not written: see [SyncResultDto.errorCode]. */
    REJECTED,
}

/**
 * One edit made on the device at [updatedAtMillis]: a delete if [isDelete], else a create-or-replace with the body that
 * belongs to [entity].
 */
@Serializable
data class SyncOperationDto(
    val entity: SyncEntity,
    val id: String,
    val updatedAtMillis: Long,
    val isDelete: Boolean = false,
    val product: ProductUpsertDto? = null,
    val supermarket: SupermarketUpsertDto? = null,
    val price: PriceUpsertDto? = null,
)

/** Body of `POST` [ApiRoutes.Sync.PUSH]: at most [ApiRoutes.Sync.MAX_OPERATIONS], applied in order. */
@Serializable
data class SyncPushDto(val operations: List<SyncOperationDto>)

/**
 * The result of one operation; a push returns them in the order of the operations. The body of the operation's entity is
 * what the server holds now, or `null` if it holds nothing this user can see.
 */
@Serializable
data class SyncResultDto(
    val id: String,
    val outcome: SyncOutcome,
    /** One of [ErrorCodes] when [SyncOutcome.REJECTED]. */
    val errorCode: String? = null,
    val product: ProductDto? = null,
    val supermarket: SupermarketDto? = null,
    val price: PriceDto? = null,
)

/**
 * Response of `GET` [ApiRoutes.Sync.CHANGES]: what changed after the cursor sent. Store [nextCursor] together with the
 * changes and send it next time; while [hasMore], ask again right away.
 */
@Serializable
data class SyncChangesDto(
    val products: List<ProductDto> = emptyList(),
    val supermarkets: List<SupermarketDto> = emptyList(),
    val prices: List<PriceDto> = emptyList(),
    val deletedProductIds: List<String> = emptyList(),
    val deletedSupermarketIds: List<String> = emptyList(),
    val deletedPriceIds: List<String> = emptyList(),
    /** Send it back as it is; what it says is up to the server. */
    val nextCursor: String,
    val hasMore: Boolean = false,
)
