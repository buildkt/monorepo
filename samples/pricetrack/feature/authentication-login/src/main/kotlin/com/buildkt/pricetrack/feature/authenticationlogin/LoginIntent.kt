package com.buildkt.pricetrack.feature.authenticationlogin

import com.buildkt.pricetrack.domain.AppError

sealed interface LoginIntent {

    data object BiometricLogin : LoginIntent

    data object BiometricLoginNoAvailable : LoginIntent

    data object CheckBiometricAvailability : LoginIntent

    /** Signs in, or creates the account, with Google. */
    data object GoogleLogin : LoginIntent

    data object Login : LoginIntent

    sealed interface LoginResult : LoginIntent {

        data object Success : LoginResult

        data class Failure(val error: AppError) : LoginResult
    }

    data class EmailChanged(val email: String) : LoginIntent

    data class EmailValidationError(val error: EmailValidationErrorType) : LoginIntent

    data object NavigateToCreateAccount : LoginIntent

    data object NavigateToForgotPassword : LoginIntent

    data class PasswordChanged(val password: String) : LoginIntent

    data class PasswordValidationError(val error: PasswordValidationErrorType?) : LoginIntent

    /** Emails the confirmation link again, after a login that failed for lack of it. */
    data object ResendVerification : LoginIntent

    sealed interface ResendVerificationResult : LoginIntent {

        data object Success : ResendVerificationResult

        data class Failure(val error: AppError) : ResendVerificationResult
    }

    data object TogglePasswordVisibility : LoginIntent
}
