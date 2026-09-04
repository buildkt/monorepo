package com.buildkt.habittracker.feature.profile

import androidx.compose.runtime.Immutable

@Immutable
data class ProfileUiState(
    val email: String? = null,
    val isLoading: Boolean = false
)
