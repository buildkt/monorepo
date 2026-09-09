package com.buildkt.pricetrack.data.remote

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
)

@Serializable
data class PriceUpdateDto(
    @SerialName("amount_cents") val amountCents: Long,
    @SerialName("recorded_at_millis") val recordedAtMillis: Long,
)

fun PriceDto.toEntity(): PriceEntity = PriceEntity(
    id = id,
    productId = productId,
    supermarketId = supermarketId,
    amountCents = amountCents,
    recordedAtMillis = recordedAtMillis,
)
