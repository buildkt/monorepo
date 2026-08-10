package com.buildkt.pricetrack.feature.accountdetail

import androidx.compose.runtime.Immutable

@Immutable
sealed interface AccountDetailUiState {
    data object Loading : AccountDetailUiState
    data class Success(
        val userId: String,
        val email: String, // Assuming we can get this
    ) : AccountDetailUiState
    data class Error(val message: String) : AccountDetailUiState
}
