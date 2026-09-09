package com.buildkt.supermarket.feature.auth

import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.repository.UserRepository

fun performLogin(repository: UserRepository) =
    sideEffect<LoginUiState, LoginIntent> { state, _ ->
        if (!state.isFormValid) {
            return@sideEffect LoginIntent.LoginResult.Failure("Please fill in all fields correctly")
        }

        try {
            repository.login(state.email, state.password)
            LoginIntent.LoginResult.Success
        } catch (e: Exception) {
            LoginIntent.LoginResult.Failure(
                message = e.message ?: "Login failed. Please try again."
            )
        }
    }
