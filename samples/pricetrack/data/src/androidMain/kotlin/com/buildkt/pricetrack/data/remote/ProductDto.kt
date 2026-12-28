package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.data.local.PendingSyncState
import com.buildkt.pricetrack.data.local.ProductEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("helper_text") val helperText: String?,
    @SerialName("barcode") val barcode: String? = null,
    @SerialName("brand") val brand: String? = null,
    @SerialName("image_path") val imagePath: String? = null,
    @SerialName("updated_at_millis") val updatedAtMillis: Long? = null,
)

@Serializable
data class ProductUpdateDto(
    @SerialName("name") val name: String,
    @SerialName("helper_text") val helperText: String?,
    @SerialName("barcode") val barcode: String? = null,
    @SerialName("brand") val brand: String? = null,
    @SerialName("image_path") val imagePath: String? = null,
    @SerialName("updated_at_millis") val updatedAtMillis: Long? = null,
)

fun ProductDto.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    helperText = helperText,
    barcode = barcode,
    brand = brand,
    imagePath = imagePath,
    updatedAtMillis = updatedAtMillis ?: System.currentTimeMillis(),
    pendingSyncState = PendingSyncState.SYNCED,
    isDeleted = false,
)
