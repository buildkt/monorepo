package com.buildkt.pricetrack.feature.accountmenu

import androidx.compose.runtime.Immutable

@Immutable
data class AccountMenuUiState(
    val isLoggedIn: Boolean = false,
    val isBiometricEnabled: Boolean = false,
)
