package com.buildkt.supermarket.feature.auth

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.supermarket.domain.repository.UserRepository
import javax.inject.Inject

@MviSideEffects(uiState = LoginUiState::class)
class LoginSideEffects @Inject constructor(
    private val userRepository: UserRepository,
) : LoginSideEffectMap {

    override val backClicked = navigateToEvent(NavigationEvent.PopBack)
    override val loginClicked = performLogin(userRepository)
    override val loginResultSuccess = navigateToEvent(NavigationEvent.PopBack)
    override val continueAsGuestClicked = navigateToEvent(NavigationEvent.PopBack)

    override val emailChanged = null
    override val passwordChanged = null
    override val loginResultFailure = null
}
