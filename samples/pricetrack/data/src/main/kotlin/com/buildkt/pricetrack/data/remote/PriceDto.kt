package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.PriceEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PriceDto(
    @SerialName("id") val id: String,
    @SerialName("product_id") val productId: String,
    @SerialName("supermarket_id") val supermarketId: String,
    @SerialName("amount_cents") val amountCents: Long,
    @SerialName("recorded_at_millis") val recordedAtMillis: Long,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("updated_at_millis") val updatedAtMillis: Long? = null,
)

@Serializable
data class PriceUpdateDto(
    @SerialName("amount_cents") val amountCents: Long,
    @SerialName("recorded_at_millis") val recordedAtMillis: Long,
    @SerialName("updated_at_millis") val updatedAtMillis: Long? = null,
)

fun PriceDto.toEntity(): PriceEntity = PriceEntity(
    id = id,
    productId = productId,
    supermarketId = supermarketId,
    amountCents = amountCents,
    recordedAtMillis = recordedAtMillis,
    updatedAtMillis = updatedAtMillis ?: System.currentTimeMillis(),
    pendingSyncState = PendingSyncState.SYNCED,
    isDeleted = false,
)
