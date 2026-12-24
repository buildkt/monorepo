package com.buildkt.pricetrack.api

import kotlinx.serialization.Serializable

/**
 * A product of the shared catalog. [imagePath] is relative: load it from [ApiRoutes.Images.download].
 * [updatedAtMillis] is set by the server on every write.
 */
@Serializable
data class ProductDto(
    val id: String,
    val name: String,
    val helperText: String? = null,
    val barcode: String? = null,
    val brand: String? = null,
    val imagePath: String? = null,
    val updatedAtMillis: Long,
)

/** Body of `PUT` [ApiRoutes.Products.byId]: creates the product with that id, or replaces it. */
@Serializable
data class ProductUpsertDto(
    val name: String,
    val helperText: String? = null,
    val barcode: String? = null,
    val brand: String? = null,
    val imagePath: String? = null,
)

/** A supermarket. [ownerId] is `null` for the shared ones every user sees, else the user who added it. */
@Serializable
data class SupermarketDto(
    val id: String,
    val name: String,
    val logoUri: String,
    val mapsLink: String,
    val ownerId: String? = null,
    val updatedAtMillis: Long,
)

/** Body of `PUT` [ApiRoutes.Supermarkets.byId]. */
@Serializable
data class SupermarketUpsertDto(val name: String, val logoUri: String, val mapsLink: String)

/** A price the signed-in user recorded for a product at a supermarket. */
@Serializable
data class PriceDto(
    val id: String,
    val productId: String,
    val supermarketId: String,
    val amountCents: Long,
    val recordedAtMillis: Long,
    val updatedAtMillis: Long,
)

/** Body of `PUT` [ApiRoutes.Prices.byId]. */
@Serializable
data class PriceUpsertDto(
    val productId: String,
    val supermarketId: String,
    val amountCents: Long,
    val recordedAtMillis: Long,
)

/** Response of an image upload: the path to store with the product. */
@Serializable
data class ImageUploadDto(val imagePath: String)
