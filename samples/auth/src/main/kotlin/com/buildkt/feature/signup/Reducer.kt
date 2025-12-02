package com.buildkt.feature.signup

import com.buildkt.mvi.Reducer

class SignupReducer : Reducer<SignupUiState, SignUpIntent>() {

    override fun SignupUiState.reduce(intent: SignUpIntent) = when (intent) {
        is SignUpIntent.UsernameChanged -> copy(username = intent.value, usernameError = null)
        is SignUpIntent.UsernameValidationError -> copy(usernameError = intent.error)

        is SignUpIntent.EmailChanged -> copy(email = intent.value, emailError = null)
        is SignUpIntent.EmailValidationError -> copy(emailError = intent.error)

        is SignUpIntent.PhoneNumberChanged -> copy(
            phoneNumber = intent.value,
            phoneNumberError = null
        )

        is SignUpIntent.PhoneNumberValidationError -> copy(phoneNumberError = intent.error)

        is SignUpIntent.PasswordChanged -> copy(password = intent.value, passwordError = null)
        is SignUpIntent.PasswordValidationError -> copy(passwordError = intent.error)

        is SignUpIntent.TogglePasswordVisibility -> copy(isPasswordVisible = !isPasswordVisible)

        is SignUpIntent.SignupClicked -> copy(isLoading = true, signupError = null)
        is SignUpIntent.SignupSuccess -> copy(isLoading = false)
        is SignUpIntent.SignupFailed -> copy(isLoading = false, signupError = intent.error)

        else -> this
    }
}
