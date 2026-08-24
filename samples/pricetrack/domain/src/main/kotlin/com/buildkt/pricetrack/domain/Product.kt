package com.buildkt.pricetrack.domain

import java.math.BigDecimal

data class Product(
    val id: String,
    val name: String,
    val helperText: String?,
    val sincePrice: BigDecimal? = null,
    val imageUrl: String? = null,
    val imagePath: String? = null,
)
