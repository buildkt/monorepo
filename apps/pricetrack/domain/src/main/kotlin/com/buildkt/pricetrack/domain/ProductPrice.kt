package com.buildkt.pricetrack.domain

data class ProductPrice(
    val id: String,
    val productId: String,
    val supermarketId: String,
    val amountCents: Long,
    val recordedAtMillis: Long,
)

data class PriceWithSupermarket(
    val price: ProductPrice,
    val supermarket: Supermarket,
)

fun formatEuros(amountCents: Long): String = "€%.2f".format(amountCents / 100.0)
