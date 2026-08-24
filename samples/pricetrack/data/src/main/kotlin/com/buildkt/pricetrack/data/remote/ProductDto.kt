package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.data.local.ProductEntity
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("helper_text") val helperText: String?,
    @SerialName("image_path") val imagePath: String? = null,
)

@Serializable
data class ProductUpdateDto(
    @SerialName("name") val name: String,
    @SerialName("helper_text") val helperText: String?,
    @SerialName("image_path") val imagePath: String? = null,
)

fun ProductDto.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    helperText = helperText,
    imagePath = imagePath,
)
