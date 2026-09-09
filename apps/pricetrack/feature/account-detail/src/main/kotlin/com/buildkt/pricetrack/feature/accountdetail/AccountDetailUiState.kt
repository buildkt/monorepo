package com.buildkt.pricetrack.feature.accountdetail

import androidx.compose.runtime.Immutable
import com.buildkt.pricetrack.domain.AppError

@Immutable
data class AccountDetailUiState(
    val userId: String = "",
    val email: String? = null,
    val isLoading: Boolean = false,
    val loadError: AppError? = null,
)
