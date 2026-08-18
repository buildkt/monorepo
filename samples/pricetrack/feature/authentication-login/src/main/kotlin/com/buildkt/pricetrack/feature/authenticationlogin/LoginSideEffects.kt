package com.buildkt.pricetrack.feature.authenticationlogin

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.AuthRepository
import java.util.regex.Pattern
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = LoginUiState::class)
class LoginSideEffects @Inject constructor(private val authRepository: AuthRepository) : LoginSideEffectMap() {

    override val login get() = login(authRepository)

    override val emailChanged get() = ValidateEmail

    override val passwordChanged get() = ValidatePassword
}

private fun login(repository: AuthRepository) = sideEffect<LoginUiState, LoginIntent> { state, _ ->
    try {
        repository.login(state.email, state.password)
        LoginIntent.LoginResult.Success
    } catch (e: AppErrorException) {
        LoginIntent.LoginResult.Failure(error = e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        LoginIntent.LoginResult.Failure(error = AppError.Unknown(e))
    }
}

private val ValidateEmail = sideEffect<LoginUiState, LoginIntent> { state, _ ->
    val emailPattern = Pattern.compile(
        "[a-zA-Z0-9+._%\\-]{1,256}@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+"
    )

    when {
        state.email.isBlank() -> LoginIntent.EmailValidationError(error = EmailValidationErrorType.REQUIRED)
        !emailPattern.matcher(
            state.email
        ).matches() -> LoginIntent.EmailValidationError(error = EmailValidationErrorType.INVALID_FORMAT)

        else -> null
    }
}

private val ValidatePassword = sideEffect<LoginUiState, LoginIntent> { state, _ ->
    when {
        state.password.isBlank() -> LoginIntent.PasswordValidationError(error = PasswordValidationErrorType.REQUIRED)
        state.password.length < 8 -> LoginIntent.PasswordValidationError(
            error = PasswordValidationErrorType.AT_LEAST_8_CHARS
        )
        else -> null
    }
}
