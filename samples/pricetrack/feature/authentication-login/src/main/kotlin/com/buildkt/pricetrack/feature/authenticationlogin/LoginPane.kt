package com.buildkt.pricetrack.feature.authenticationlogin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.pricetrack.domain.AppError

@MviScreen(
    uiState = LoginUiState::class,
    intent = LoginIntent::class,
)
@Composable
fun LoginPane(
    state: LoginUiState,
    onIntent: (LoginIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        onIntent(LoginIntent.CheckBiometricAvailability)
        onIntent(LoginIntent.CheckSessionExpired)
    }

    ScreenScaffold(
        modifier = modifier,
        title = "",
        content = {
            Column(
                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)
            ) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.extraLarge))

                Text(
                    text = stringResource(id = R.string.authentication_login_welcome_headline),
                    style = TextStyle.Display
                )

                Text(
                    text = stringResource(
                        id = when {
                            state.isSessionExpired -> R.string.authentication_login_session_expired_message
                            else -> R.string.authentication_login_welcome_body
                        }
                    ),
                    style = TextStyle.Body,
                    textAlign = TextAlign.Center,
                    maxLines = 4,
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

                TextField(
                    enabled = !state.isLoading,
                    label = stringResource(id = R.string.authentication_login_email_field_label),
                    supportingText = stringResource(id = R.string.authentication_login_email_field_supporting_text),
                    value = state.email,
                    onValueChange = { onIntent(LoginIntent.EmailChanged(email = it)) },
                    errorText = when (state.emailError) {
                        EmailValidationErrorType.REQUIRED -> stringResource(
                            id = R.string.authentication_login_email_required_error
                        )
                        EmailValidationErrorType.INVALID_FORMAT -> stringResource(
                            id = R.string.authentication_login_email_invalid_format_error
                        )
                        null -> null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentType = ContentType.EmailAddress },
                )

                TextField(
                    enabled = !state.isLoading,
                    label = stringResource(id = R.string.authentication_login_password_field_label),
                    supportingText = stringResource(id = R.string.authentication_login_password_field_supporting_text),
                    value = state.password,
                    onValueChange = { onIntent(LoginIntent.PasswordChanged(password = it)) },
                    errorText = when (state.passwordError) {
                        PasswordValidationErrorType.REQUIRED -> stringResource(
                            id = R.string.authentication_login_password_required_error
                        )
                        PasswordValidationErrorType.AT_LEAST_8_CHARS -> stringResource(
                            id = R.string.authentication_login_password_min_length_error
                        )
                        null -> null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentType = ContentType.Password },
                    visualTransformation = state.passwordVisualTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { onIntent(LoginIntent.TogglePasswordVisibility) }) {
                            Icon(
                                imageVector = when {
                                    state.isPasswordVisible -> Icons.Default.VisibilityOff
                                    else -> Icons.Default.Visibility
                                },
                                contentDescription = when {
                                    state.isPasswordVisible -> stringResource(
                                        id = R.string.authentication_login_hide_password_content_description
                                    )
                                    else -> stringResource(
                                        id = R.string.authentication_login_show_password_content_description
                                    )
                                }
                            )
                        }
                    }
                )

                if (state.error != null) {
                    Text(
                        text = state.error.asString(),
                        style = TextStyle.Body,
                        color = MaterialTheme.colorScheme.error,
                        maxLines = 2,
                        modifier = Modifier.align(alignment = Alignment.Start)
                    )
                }

                if (state.canResendVerification) {
                    Button(
                        onClick = { onIntent(LoginIntent.ResendVerification) },
                        text = stringResource(id = R.string.authentication_login_resend_verification_button_label),
                        style = ButtonStyle.Outlined,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLoading,
                    )
                }

                if (state.isVerificationResent) {
                    Text(
                        text = stringResource(id = R.string.authentication_login_verification_resent_message),
                        maxLines = 2,
                        modifier = Modifier.align(alignment = Alignment.Start)
                    )
                }

                Button(
                    onClick = { onIntent(LoginIntent.NavigateToForgotPassword) },
                    text = stringResource(id = R.string.authentication_login_forgot_password_button_label),
                    style = ButtonStyle.Text,
                    enabled = !state.isLoading,
                    modifier = Modifier.align(alignment = Alignment.End),
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { onIntent(LoginIntent.Login) },
                        text = stringResource(id = R.string.authentication_login_login_button_label),
                        modifier = Modifier.weight(1f),
                        isLoading = state.isLoading,
                        enabled = state.passwordError == null && state.emailError == null
                    )

                    if (state.isBiometricAvailable) {
                        IconButton(
                            onClick = { onIntent(LoginIntent.BiometricLogin) },
                            enabled = !state.isLoading
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fingerprint,
                                contentDescription = stringResource(
                                    id = R.string.authentication_login_biometric_button_content_description
                                ),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                if (state.isGoogleAvailable) {
                    Button(
                        onClick = { onIntent(LoginIntent.GoogleLogin) },
                        text = stringResource(id = R.string.authentication_login_google_button_label),
                        style = ButtonStyle.Outlined,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !state.isLoading,
                    )
                }

                val annotatedString = buildAnnotatedString {
                    append(stringResource(id = R.string.authentication_login_dont_have_account_label))

                    withLink(
                        LinkAnnotation.Clickable(
                            tag = stringResource(id = R.string.authentication_login_create_account_link_label),
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    textDecoration = TextDecoration.Underline
                                )
                            ),
                            linkInteractionListener = { onIntent(LoginIntent.NavigateToCreateAccount) }
                        )
                    ) {
                        append(stringResource(id = R.string.authentication_login_create_account_link_label))
                    }
                }

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

                Text(text = annotatedString)
            }
        }
    )
}

/**
 * Resolves [AppError] into a user-friendly string for the Login screen.
 */
@Composable
private fun AppError.asString(): String = when (this) {
    is AppError.Data.Network -> when (type) {
        AppError.Data.NetworkType.UNAUTHORIZED -> stringResource(R.string.authentication_login_error_unauthorized)
        AppError.Data.NetworkType.NO_INTERNET -> stringResource(R.string.authentication_login_error_no_internet)
        AppError.Data.NetworkType.SERVER_ERROR,
        AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(R.string.authentication_login_error_server)
        else -> stringResource(R.string.authentication_login_error_unknown)
    }
    is AppError.Data.Local -> stringResource(R.string.authentication_login_error_unknown)
    is AppError.Auth -> when (type) {
        AppError.AuthType.NO_CREDENTIALS -> stringResource(R.string.authentication_login_error_no_credentials)
        AppError.AuthType.CANCELLED -> stringResource(R.string.authentication_login_error_auth_cancelled)
        AppError.AuthType.INTERRUPTED -> stringResource(R.string.authentication_login_error_interrupted)
        AppError.AuthType.EMAIL_NOT_VERIFIED -> stringResource(R.string.authentication_login_error_not_verified)
        AppError.AuthType.GOOGLE_SIGN_IN_FAILED -> stringResource(R.string.authentication_login_error_google)
        AppError.AuthType.LINK_EXPIRED,
        AppError.AuthType.UNKNOWN -> stringResource(R.string.authentication_login_error_unknown)
    }
    is AppError.Unknown -> stringResource(R.string.authentication_login_error_unknown)
    is AppError.ValidationError -> stringResource(R.string.authentication_login_error_unknown)
}

@PreviewLightDark
@Composable
private fun LoginPanePreview_Loading() {
    ExtendedMaterialTheme {
        LoginPane(
            state = LoginUiState(
                isLoading = true,
                isBiometricAvailable = true,
            ),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun LoginPanePreview_Success() {
    ExtendedMaterialTheme {
        LoginPane(
            state = LoginUiState(
                isBiometricAvailable = true,
                isGoogleAvailable = true,
            ),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun LoginPanePreview_error() {
    ExtendedMaterialTheme {
        LoginPane(
            state = LoginUiState(
                error = AppError.Data.Network(
                    type = AppError.Data.NetworkType.UNAUTHORIZED,
                    message = "Invalid login credentials"
                )
            ),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun LoginPanePreview_sessionExpired() {
    ExtendedMaterialTheme {
        LoginPane(
            state = LoginUiState(isSessionExpired = true),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun LoginPanePreview_notVerified() {
    ExtendedMaterialTheme {
        LoginPane(
            state = LoginUiState(
                email = "ada@example.com",
                error = AppError.Auth(AppError.AuthType.EMAIL_NOT_VERIFIED)
            ),
            onIntent = {}
        )
    }
}
