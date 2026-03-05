package com.buildkt.supermarket.feature.profile

import com.buildkt.mvi.sideEffect
import com.buildkt.supermarket.domain.repository.UserRepository
import kotlinx.coroutines.flow.firstOrNull

fun loadUserProfile(repository: UserRepository) =
    sideEffect<ProfileUiState, ProfileIntent> { _, _ ->
        try {
            val user = repository.getCurrentUser().firstOrNull()
            ProfileIntent.UserLoaded(
                isLoggedIn = user != null,
                userName = user?.displayName,
                userEmail = user?.email,
                avatarUrl = user?.avatarUrl,
            )
        } catch (e: Exception) {
            ProfileIntent.UserLoaded(
                isLoggedIn = false,
                userName = null,
                userEmail = null,
                avatarUrl = null,
            )
        }
    }

fun performLogout(repository: UserRepository) =
    sideEffect<ProfileUiState, ProfileIntent> { _, _ ->
        try {
            repository.logout()
            ProfileIntent.LogoutResult(success = true)
        } catch (e: Exception) {
            ProfileIntent.LogoutResult(success = false)
        }
    }
