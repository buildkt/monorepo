package com.buildkt.pricetrack.feature.authentication.login

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.SideEffect
import com.buildkt.mvi.SideEffectResult
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.repository.AuthRepository
import javax.inject.Inject

@MviSideEffects(uiState = LoginUiState::class)
class LoginSideEffects @Inject constructor(
    private val authRepository: AuthRepository
) : LoginSideEffectMap() {

    override val onLoginClicked get() = login(authRepository)

    override val onCreateAccountClicked get() = navigateToRoute<LoginUiState, LoginIntent, LoginIntent.OnCreateAccountClicked> { _, _ ->
        "pricetrack/auth/create"
    }

    override val onLoginResult get() = SideEffect<LoginUiState, LoginIntent> { _, intent ->
        if (intent is LoginIntent.OnLoginResult && intent.result.isSuccess) {
            SideEffectResult.Navigation(NavigationEvent.To("pricetrack/supermarkets"))
        } else {
            SideEffectResult.NoOp
        }
    }
}

private fun login(repository: AuthRepository) = sideEffect<LoginUiState, LoginIntent> { state, _ ->
    val result = repository.login(state.email, state.password)
    LoginIntent.OnLoginResult(result.map { })
}
