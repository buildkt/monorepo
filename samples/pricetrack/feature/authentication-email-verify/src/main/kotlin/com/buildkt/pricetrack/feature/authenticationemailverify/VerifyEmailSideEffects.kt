package com.buildkt.pricetrack.feature.authenticationemailverify

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = VerifyEmailUiState::class)
class VerifyEmailSideEffects @Inject constructor(private val authRepository: AuthRepository) :
    VerifyEmailSideEffectMap() {

    override val verify
        get() = sideEffect<VerifyEmailUiState, VerifyEmailIntent.Verify, VerifyEmailIntent> { state, intent ->
            // The state from before this intent: already started means the screen was only recreated
            if (state.isStarted) null else verify(authRepository, intent.token)
        }

    override val retry
        get() = sideEffect<VerifyEmailUiState, VerifyEmailIntent.Retry, VerifyEmailIntent> { _, intent ->
            verify(authRepository, intent.token)
        }
}

private suspend fun verify(repository: AuthRepository, token: String): VerifyEmailIntent = try {
    repository.verifyEmail(token)
    VerifyEmailIntent.VerifyResult.Success
} catch (e: AppErrorException) {
    VerifyEmailIntent.VerifyResult.Failure(error = e.error)
} catch (e: Exception) {
    if (e is CancellationException) throw e
    VerifyEmailIntent.VerifyResult.Failure(error = AppError.Unknown(e))
}
