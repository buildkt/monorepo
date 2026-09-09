package com.buildkt.pricetrack.feature.authenticationlogin

import androidx.biometric.BiometricManager
import androidx.credentials.CreatePasswordRequest
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.GetPasswordOption
import androidx.credentials.PasswordCredential
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialInterruptedException
import androidx.credentials.exceptions.GetCredentialUnknownException
import androidx.credentials.exceptions.NoCredentialException
import com.buildkt.activityprovider.ActivityProvider
import com.buildkt.activityprovider.requireCurrentActivity
import com.buildkt.mvi.MviSideEffects
import com.buildkt.mvi.sideEffect
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.AppErrorException
import com.buildkt.pricetrack.domain.repository.AuthRepository
import com.buildkt.pricetrack.feature.authenticationlogin.LoginIntent.BiometricAvailabilityUpdate
import com.buildkt.pricetrack.feature.authenticationlogin.LoginIntent.BiometricLogin
import java.util.regex.Pattern
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

@MviSideEffects(uiState = LoginUiState::class)
class LoginSideEffects @Inject constructor(
    private val biometricManager: BiometricManager,
    private val credentialManager: CredentialManager,
    private val authRepository: AuthRepository,
    private val activityProvider: ActivityProvider,
) : LoginSideEffectMap() {

    override val checkBiometricAvailability get() = checkBiometricAvailability(biometricManager, authRepository)

    override val biometricAvailabilityUpdate get() = launchAutoBiometricLoginBasedOnBiometricsAvailability()

    override val biometricLogin get() = biometricLogin(credentialManager, authRepository, activityProvider)

    override val login get() = login(credentialManager, authRepository, activityProvider)

    override val emailChanged get() = ValidateEmail

    override val passwordChanged get() = ValidatePassword
}

private fun login(
    credentialManager: CredentialManager,
    repository: AuthRepository,
    activityProvider: ActivityProvider
) = sideEffect<LoginUiState, LoginIntent> { state, _ ->
    try {
        repository.login(state.email, state.password)

        // Store a new password credential in the credential store
        val request = CreatePasswordRequest(id = state.email, state.password)
        credentialManager.createCredential(context = activityProvider.requireCurrentActivity(), request)

        LoginIntent.LoginResult.Success
    } catch (e: AppErrorException) {
        LoginIntent.LoginResult.Failure(error = e.error)
    } catch (e: Exception) {
        if (e is CancellationException) throw e
        LoginIntent.LoginResult.Failure(error = AppError.Unknown(throwable = e))
    }
}

private fun biometricLogin(
    credentialManager: CredentialManager,
    repository: AuthRepository,
    activityProvider: ActivityProvider,
) = sideEffect<LoginUiState, LoginIntent> { _, _ ->
    try {
        val getCredRequest = GetCredentialRequest(credentialOptions = listOf(GetPasswordOption()))
        val result = credentialManager.getCredential(
            context = activityProvider.requireCurrentActivity(),
            getCredRequest
        )
        val credential = result.credential

        if (credential is PasswordCredential) {
            repository.login(email = credential.id, credential.password)
            LoginIntent.LoginResult.Success
        } else {
            LoginIntent.LoginResult.Failure(error = AppError.Auth(type = AppError.AuthType.NO_CREDENTIALS))
        }
    } catch (e: Exception) {
        if (e is CancellationException) throw e

        val appError = when (e) {
            is NoCredentialException -> AppError.Auth(type = AppError.AuthType.NO_CREDENTIALS, message = e.message)
            is GetCredentialCancellationException -> AppError.Auth(
                type = AppError.AuthType.CANCELLED,
                message = e.message
            )
            is GetCredentialInterruptedException -> AppError.Auth(
                type = AppError.AuthType.INTERRUPTED,
                message = e.message
            )
            is GetCredentialUnknownException -> AppError.Auth(type = AppError.AuthType.UNKNOWN, message = e.message)
            is AppErrorException -> e.error
            else -> AppError.Unknown(e)
        }

        LoginIntent.LoginResult.Failure(error = appError)
    }
}

private fun checkBiometricAvailability(
    biometricManager: BiometricManager,
    repository: AuthRepository
) = sideEffect<LoginUiState, LoginIntent> { _, _ ->
    val canAuthenticate = biometricManager.canAuthenticate(
        /* authenticators = */
        BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
    )
    val isHardwareAvailable =
        canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS ||
            canAuthenticate == BiometricManager.BIOMETRIC_STATUS_UNKNOWN
    val isEnabled = repository.isBiometricEnabled.first()

    BiometricAvailabilityUpdate(isAvailable = isHardwareAvailable && isEnabled)
}

private fun launchAutoBiometricLoginBasedOnBiometricsAvailability() = sideEffect<LoginUiState, LoginIntent> {
        _,
        intent
    ->
    when {
        intent !is BiometricAvailabilityUpdate -> null
        !intent.isAvailable -> null
        else -> BiometricLogin
    }
}

private val ValidateEmail = sideEffect<LoginUiState, LoginIntent> { _, intent ->
    if (intent !is LoginIntent.EmailChanged) return@sideEffect null

    val emailPattern = Pattern
        .compile(
            /* regex = */
            "[a-zA-Z0-9+._%\\-]{1,256}@[a-zA-Z0-9][a-zA-Z0-9\\-]{0,64}(\\.[a-zA-Z0-9][a-zA-Z0-9\\-]{0,25})+"
        )

    when {
        intent.email.isBlank() -> LoginIntent.EmailValidationError(error = EmailValidationErrorType.REQUIRED)
        !emailPattern.matcher(
            intent.email
        ).matches() -> LoginIntent.EmailValidationError(error = EmailValidationErrorType.INVALID_FORMAT)
        else -> null
    }
}

private val ValidatePassword = sideEffect<LoginUiState, LoginIntent> { _, intent ->
    if (intent !is LoginIntent.PasswordChanged) return@sideEffect null

    when {
        intent.password.isBlank() -> LoginIntent.PasswordValidationError(error = PasswordValidationErrorType.REQUIRED)
        intent.password.length < 8 -> LoginIntent.PasswordValidationError(
            error = PasswordValidationErrorType.AT_LEAST_8_CHARS
        )
        else -> null
    }
}
