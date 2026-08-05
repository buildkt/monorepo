package com.buildkt.pricetrack.feature.authentication.login

import com.buildkt.mvi.Reducer

val LoginReducer: Reducer<LoginUiState, LoginIntent> = Reducer { state, intent ->
    when (intent) {
        is LoginIntent.OnEmailChanged -> state.copy(email = intent.email)
        is LoginIntent.OnPasswordChanged -> state.copy(password = intent.password)
        is LoginIntent.OnLoginClicked -> state.copy(isLoading = true, error = null)
        is LoginIntent.OnLoginResult -> when {
            intent.result.isSuccess -> state.copy(isLoading = false)
            else -> state.copy(isLoading = false, error = intent.result.exceptionOrNull()?.message)
        }
        is LoginIntent.OnCreateAccountClicked -> state
    }
}
