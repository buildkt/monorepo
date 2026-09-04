package com.buildkt.habittracker.feature.auth

import com.buildkt.mvi.Reducer

val AuthReducer: Reducer<AuthUiState, AuthIntent> = Reducer { state, intent ->
    when (intent) {
        is AuthIntent.EmailChanged -> state.copy(email = intent.email, error = null)
        is AuthIntent.PasswordChanged -> state.copy(password = intent.password, error = null)
        is AuthIntent.ToggleMode -> state.copy(isLoginMode = !state.isLoginMode, error = null)
        is AuthIntent.Submit -> state.copy(isLoading = true, error = null)
        is AuthIntent.AuthResult.Success -> state.copy(isLoading = false)
        is AuthIntent.AuthResult.Failure -> state.copy(isLoading = false, error = intent.error)
    }
}
