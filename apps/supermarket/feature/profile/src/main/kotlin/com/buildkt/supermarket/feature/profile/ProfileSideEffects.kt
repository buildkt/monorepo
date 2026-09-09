package com.buildkt.supermarket.feature.profile

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.supermarket.domain.repository.UserRepository
import javax.inject.Inject

@MviSideEffects(uiState = ProfileUiState::class)
class ProfileSideEffects @Inject constructor(
    private val userRepository: UserRepository,
) : ProfileSideEffectMap {

    override val paneLaunched = loadUserProfile(userRepository)
    override val loginClicked = navigateToRoute { _, _ -> "supermarket/login" }
    override val confirmLogout = performLogout(userRepository)
    override val myOrdersClicked = navigateToRoute { _, _ -> "supermarket/orders" }

    override val logoutClicked = null
    override val cancelLogout = null
    override val userLoaded = null
    override val logoutResult = null
    override val backClicked = null
}
