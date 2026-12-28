package com.buildkt.pricetrack.feature.authenticationpasswordforgot

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = ForgotPasswordUiState::class)
class ForgotPasswordSideEffects @Inject constructor(private val authRepository: AuthRepository) :
    ForgotPasswordSideEffectMap() {

    override val requestReset get() = requestReset(authRepository)
}

private fun requestReset(repository: AuthRepository) =
    sideEffect<ForgotPasswordUiState, ForgotPasswordIntent> { state, _ ->
        try {
            repository.requestPasswordReset(state.email.trim())
            ForgotPasswordIntent.RequestResetResult.Success
        } catch (e: AppErrorException) {
            ForgotPasswordIntent.RequestResetResult.Failure(error = e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            ForgotPasswordIntent.RequestResetResult.Failure(error = AppError.Unknown(e))
        }
    }
