package com.buildkt.habittracker.feature.auth

import androidx.compose.runtime.Immutable
import com.buildkt.habittracker.domain.AppError

@Immutable
data class AuthUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AppError? = null,
    val isLoginMode: Boolean = true
)
