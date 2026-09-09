package com.buildkt.pricetrack.feature.supermarketdetail

import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket

data class SupermarketDetailUiState(
    val supermarketId: String = "",
    val supermarket: Supermarket? = null,
    val isLoading: Boolean = false,
    val loadError: AppError? = null,
)
