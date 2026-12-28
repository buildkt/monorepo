package com.buildkt.pricetrack.feature.authenticationpasswordreset

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = ResetPasswordUiState::class)
class ResetPasswordSideEffects @Inject constructor(private val authRepository: AuthRepository) :
    ResetPasswordSideEffectMap() {

    override val savePassword get() = savePassword(authRepository)
}

private fun savePassword(repository: AuthRepository) =
    sideEffect<ResetPasswordUiState, ResetPasswordIntent.SavePassword, ResetPasswordIntent> { state, intent ->
        try {
            repository.resetPassword(token = intent.token, newPassword = state.password)
            ResetPasswordIntent.SavePasswordResult.Success
        } catch (e: AppErrorException) {
            ResetPasswordIntent.SavePasswordResult.Failure(error = e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            ResetPasswordIntent.SavePasswordResult.Failure(error = AppError.Unknown(e))
        }
    }
