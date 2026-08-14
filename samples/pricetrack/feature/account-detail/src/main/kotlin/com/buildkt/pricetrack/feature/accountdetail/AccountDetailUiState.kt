package com.buildkt.pricetrack.feature.accountdetail

import androidx.compose.runtime.Immutable

@Immutable
data class AccountDetailUiState(
    val userId: String = "",
    val email: String = "",
    val isLoading: Boolean = false,
    val loadError: Throwable? = null,
)
