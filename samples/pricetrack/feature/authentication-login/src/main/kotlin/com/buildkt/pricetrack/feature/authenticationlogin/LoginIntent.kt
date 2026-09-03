package com.buildkt.pricetrack.feature.authenticationlogin

import com.buildkt.pricetrack.domain.AppError

sealed interface LoginIntent {

    data class BiometricAvailabilityUpdate(val isAvailable: Boolean) : LoginIntent

    data object BiometricLogin : LoginIntent

    data object CheckBiometricAvailability : LoginIntent

    data object Login : LoginIntent

    sealed interface LoginResult : LoginIntent {

        data object Success : LoginResult

        data class Failure(val error: AppError) : LoginResult
    }

    data class EmailChanged(val email: String) : LoginIntent

    data class EmailValidationError(val error: EmailValidationErrorType) : LoginIntent

    data object NavigateToCreateAccount : LoginIntent

    data class PasswordChanged(val password: String) : LoginIntent

    data class PasswordValidationError(val error: PasswordValidationErrorType?) : LoginIntent

    data object TogglePasswordVisibility : LoginIntent
}
