package com.buildkt.pricetrack.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OpenFoodFactsResponse(
    val product: OpenFoodFactsProduct? = null,
    val errors: List<OpenFoodFactsErrors> = emptyList(),
    val status: String,
)

@Serializable
data class OpenFoodFactsProduct(
    @SerialName("_id") val id: String? = null,
    @SerialName("product_name") val productName: String? = null,
    @SerialName("brands") val brands: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("image_front_url") val imageFrontUrl: String? = null
)

@Serializable
data class OpenFoodFactsErrors(
    @SerialName("field") val field: OpenFoodFactsError? = null,
    @SerialName("message") val message: OpenFoodFactsError? = null,
)

@Serializable
data class OpenFoodFactsError(
    @SerialName("id") val id: String? = null,
)
