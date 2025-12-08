package com.buildkt.feature.signup

import com.buildkt.mvi.Reducer

val signupReducer = Reducer<SignupUiState, SignUpIntent> { state, intent ->

    when (intent) {
        is SignUpIntent.UsernameChanged -> state.copy(username = intent.value, usernameError = null)
        is SignUpIntent.UsernameValidationError -> state.copy(usernameError = intent.error)

        is SignUpIntent.EmailChanged -> state.copy(email = intent.value, emailError = null)
        is SignUpIntent.EmailValidationError -> state.copy(emailError = intent.error)

        is SignUpIntent.PhoneNumberChanged -> state.copy(
            phoneNumber = intent.value,
            phoneNumberError = null
        )

        is SignUpIntent.PhoneNumberValidationError -> state.copy(phoneNumberError = intent.error)

        is SignUpIntent.PasswordChanged -> state.copy(password = intent.value, passwordError = null)
        is SignUpIntent.PasswordValidationError -> state.copy(passwordError = intent.error)

        is SignUpIntent.TogglePasswordVisibility -> state.copy(isPasswordVisible = !state.isPasswordVisible)

        is SignUpIntent.SignupClicked -> state.copy(isLoading = true, signupError = null)
        is SignUpIntent.SignupSuccess -> state.copy(isLoading = false)
        is SignUpIntent.SignupFailed -> state.copy(isLoading = false, signupError = intent.error)

        else -> state
    }
}
