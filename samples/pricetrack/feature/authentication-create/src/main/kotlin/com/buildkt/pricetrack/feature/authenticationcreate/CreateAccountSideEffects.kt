package com.buildkt.pricetrack.feature.authenticationcreate

import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.AuthRepository
import java.util.regex.Pattern
import javax.inject.Inject
import kotlinx.coroutines.CancellationException

@MviSideEffects(uiState = CreateAccountUiState::class)
class CreateAccountSideEffects @Inject constructor(private val authRepository: AuthRepository) :
    CreateAccountSideEffectMap() {

    override val createAccount get() = createAccount(authRepository)

    override val resendVerification get() = resendVerification(authRepository)

    override val emailChanged get() = ValidateEmail

    override val passwordChanged get() = ValidatePassword
}

private fun createAccount(repository: AuthRepository) = sideEffect<CreateAccountUiState, CreateAccountIntent> {
        state,
        _
    ->
    try {
        repository.signUp(state.email, state.password)
        CreateAccountIntent.CreateAccountResult.Success
    } catch (e: AppErrorException) {
        CreateAccountIntent.CreateAccountResult.Failure(error = e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        CreateAccountIntent.CreateAccountResult.Failure(error = AppError.Unknown(e))
    }
}

private fun resendVerification(repository: AuthRepository) =
    sideEffect<CreateAccountUiState, CreateAccountIntent> { state, _ ->
        try {
            repository.resendVerification(state.email)
            CreateAccountIntent.ResendVerificationResult.Success
        } catch (e: AppErrorException) {
            CreateAccountIntent.ResendVerificationResult.Failure(error = e.error)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            CreateAccountIntent.ResendVerificationResult.Failure(error = AppError.Unknown(e))
        }
    }

private val ValidateEmail =
    sideEffect<CreateAccountUiState, CreateAccountIntent.EmailChanged, CreateAccountIntent> { _, intent ->
        val emailPattern = Pattern.compile(
            "[a-zA-Z0-9+._%\\-]{1,256}@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+"
        )

        when {
            intent.email.isBlank() -> CreateAccountIntent.EmailValidationError(
                error = EmailValidationErrorType.REQUIRED
            )
            !emailPattern.matcher(
                intent.email
            ).matches() -> CreateAccountIntent.EmailValidationError(error = EmailValidationErrorType.INVALID_FORMAT)
            else -> null
        }
    }

private val ValidatePassword =
    sideEffect<CreateAccountUiState, CreateAccountIntent.PasswordChanged, CreateAccountIntent> { _, intent ->
        when {
            intent.password.isBlank() -> CreateAccountIntent.PasswordValidationError(
                error = PasswordValidationErrorType.REQUIRED
            )
            intent.password.length < 8 -> CreateAccountIntent.PasswordValidationError(
                error = PasswordValidationErrorType.AT_LEAST_8_CHARS
            )
            else -> null
        }
    }
