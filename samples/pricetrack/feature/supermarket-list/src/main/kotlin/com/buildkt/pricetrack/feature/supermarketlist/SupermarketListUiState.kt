package com.buildkt.pricetrack.feature.supermarketlist

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket

@Immutable
data class SupermarketListUiState(
    val supermarkets: List<Supermarket> = emptyList(),
    val isLoading: Boolean = false,
    val isSelectionMode: Boolean = false,
    val loadError: AppError? = null,
)
