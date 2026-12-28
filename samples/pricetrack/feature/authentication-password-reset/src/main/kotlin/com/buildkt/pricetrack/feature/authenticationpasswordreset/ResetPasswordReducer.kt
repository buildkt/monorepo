package com.buildkt.pricetrack.feature.authenticationpasswordreset

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val ResetPasswordReducer: Reducer<ResetPasswordUiState, ResetPasswordIntent> = Reducer { state, intent ->
    when (intent) {
        is ResetPasswordIntent.NavigateToForgotPassword -> state

        is ResetPasswordIntent.NavigateToLogin -> state

        is ResetPasswordIntent.PasswordChanged -> state.copy(password = intent.password, error = null)

        is ResetPasswordIntent.SavePassword -> state.copy(isLoading = true, error = null)

        // Don't keep the password in memory once it's saved
        is ResetPasswordIntent.SavePasswordResult.Success ->
            state.copy(isLoading = false, isSaved = true, password = "")

        is ResetPasswordIntent.SavePasswordResult.Failure -> state.copy(isLoading = false, error = intent.error)

        is ResetPasswordIntent.TogglePasswordVisibility -> state.copy(isPasswordVisible = !state.isPasswordVisible)
    }
}
