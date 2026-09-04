package com.buildkt.habittracker.feature.auth

import com.buildkt.habittracker.domain.AppError

sealed interface AuthIntent {
    data class EmailChanged(val email: String) : AuthIntent
    data class PasswordChanged(val password: String) : AuthIntent
    data object ToggleMode : AuthIntent
    data object Submit : AuthIntent

    sealed interface AuthResult : AuthIntent {
        data object Success : AuthResult
        data class Failure(val error: AppError) : AuthResult
    }
}
