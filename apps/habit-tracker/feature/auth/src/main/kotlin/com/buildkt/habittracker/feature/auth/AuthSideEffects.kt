package com.buildkt.habittracker.feature.auth

import com.buildkt.habittracker.domain.AppError
import com.buildkt.habittracker.domain.AppErrorException
import com.buildkt.habittracker.domain.repository.AuthRepository
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = AuthUiState::class)
class AuthSideEffects @Inject constructor(
    private val authRepository: AuthRepository
) : AuthSideEffectMap() {

    override val submit get() = submit(authRepository)
}

private fun submit(repository: AuthRepository) = sideEffect<AuthUiState, AuthIntent> { state, _ ->
    try {
        if (state.isLoginMode) {
            repository.login(state.email, state.password)
        } else {
            repository.signUp(state.email, state.password)
        }
        AuthIntent.AuthResult.Success
    } catch (e: AppErrorException) {
        AuthIntent.AuthResult.Failure(e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        AuthIntent.AuthResult.Failure(AppError.Unknown(e))
    }
}
