package com.buildkt.pricetrack.feature.authentication.login

sealed interface LoginIntent {
    data class OnEmailChanged(val email: String) : LoginIntent
    data class OnPasswordChanged(val password: String) : LoginIntent
    data object OnLoginClicked : LoginIntent
    data object OnCreateAccountClicked : LoginIntent
    data class OnLoginResult(val result: Result<Unit>) : LoginIntent
}
