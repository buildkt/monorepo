package com.buildkt.pricetrack.feature.authenticationcreate

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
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
    uiState = CreateAccountUiState::class,
    intent = CreateAccountIntent::class,
)
@Composable
fun CreateAccountPane(
    state: CreateAccountUiState,
    onIntent: (CreateAccountIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isAwaitingVerification) {
        CheckInboxPane(state = state, onIntent = onIntent, modifier = modifier)
        return
    }

    ScreenScaffold(
        modifier = modifier,
        isLoading = state.isLoading,
        onBackClicked = { onIntent(CreateAccountIntent.NavigateBack) },
        content = {
            Column(
                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)
            ) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.extraLarge))

                Text(
                    text = stringResource(id = R.string.authentication_create_welcome_headline),
                    style = TextStyle.Display
                )

                Text(
                    text = stringResource(id = R.string.authentication_create_welcome_body),
                    style = TextStyle.Body,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

                TextField(
                    label = stringResource(id = R.string.authentication_create_email_field_label),
                    supportingText = stringResource(id = R.string.authentication_create_email_field_supporting_text),
                    value = state.email,
                    onValueChange = { onIntent(CreateAccountIntent.EmailChanged(email = it)) },
                    errorText = when (state.emailError) {
                        EmailValidationErrorType.REQUIRED -> stringResource(
                            id = R.string.authentication_create_email_required_error
                        )
                        EmailValidationErrorType.INVALID_FORMAT -> stringResource(
                            id = R.string.authentication_create_email_invalid_format_error
                        )
                        null -> null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentType = ContentType.EmailAddress },
                )

                TextField(
                    label = stringResource(id = R.string.authentication_create_password_field_label),
                    supportingText = stringResource(id = R.string.authentication_create_password_field_supporting_text),
                    value = state.password,
                    onValueChange = { onIntent(CreateAccountIntent.PasswordChanged(password = it)) },
                    errorText = when (state.passwordError) {
                        PasswordValidationErrorType.REQUIRED -> stringResource(
                            id = R.string.authentication_create_password_required_error
                        )
                        PasswordValidationErrorType.AT_LEAST_8_CHARS -> stringResource(
                            id = R.string.authentication_create_password_min_length_error
                        )
                        null -> null
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .semantics { contentType = ContentType.Password },
                    visualTransformation = state.passwordVisualTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { onIntent(CreateAccountIntent.TogglePasswordVisibility) }) {
                            Icon(
                                imageVector = when {
                                    state.isPasswordVisible -> Icons.Filled.VisibilityOff
                                    else -> Icons.Filled.Visibility
                                },
                                contentDescription = when {
                                    state.isPasswordVisible -> stringResource(
                                        id = R.string.authentication_create_hide_password_content_description
                                    )
                                    else -> stringResource(
                                        id = R.string.authentication_create_show_password_content_description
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
                        modifier = Modifier.align(alignment = Alignment.Start)
                    )
                }

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

                Button(
                    onClick = { onIntent(CreateAccountIntent.CreateAccount) },
                    text = stringResource(R.string.authentication_create_account_button_label),
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading && state.email.isNotBlank() && state.password.isNotBlank()
                )

                val annotatedString = buildAnnotatedString {
                    append(stringResource(id = R.string.authentication_create_already_have_an_account_label))

                    withLink(
                        LinkAnnotation.Clickable(
                            tag = stringResource(id = R.string.authentication_create_login_link_label),
                            styles = TextLinkStyles(
                                style = SpanStyle(
                                    color = MaterialTheme.colorScheme.primary,
                                    textDecoration = TextDecoration.Underline
                                )
                            ),
                            linkInteractionListener = { onIntent(CreateAccountIntent.NavigateToLogin) }
                        )
                    ) {
                        append(stringResource(id = R.string.authentication_create_login_link_label))
                    }
                }

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

                Text(text = annotatedString)
            }
        }
    )
}

@Composable
private fun CheckInboxPane(
    state: CreateAccountUiState,
    onIntent: (CreateAccountIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        onBackClicked = { onIntent(CreateAccountIntent.NavigateToLogin) },
        content = {
            Column(
                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium)
            ) {
                Text(
                    text = stringResource(R.string.authentication_create_inbox_headline),
                    style = TextStyle.Display,
                    maxLines = 2,
                )
                Text(text = stringResource(R.string.authentication_create_inbox_body, state.email), maxLines = 5)
                if (state.isVerificationResent) {
                    Text(text = stringResource(R.string.authentication_create_inbox_resent_message), maxLines = 2)
                }
                if (state.error != null) {
                    Text(text = state.error.asString(), color = MaterialTheme.colorScheme.error, maxLines = 2)
                }
                Button(
                    onClick = { onIntent(CreateAccountIntent.NavigateToLogin) },
                    text = stringResource(R.string.authentication_create_inbox_login_button),
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = { onIntent(CreateAccountIntent.ResendVerification) },
                    text = stringResource(R.string.authentication_create_inbox_resend_button),
                    style = ButtonStyle.Outlined,
                    isLoading = state.isLoading,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    )
}

/**
 * Resolves [AppError] into a user-friendly string for the Create Account screen.
 */
@Composable
private fun AppError.asString(): String = when (this) {
    is AppError.Data.Network -> when (type) {
        AppError.Data.NetworkType.UNAUTHORIZED -> stringResource(R.string.authentication_create_error_unauthorized)
        AppError.Data.NetworkType.CONFLICT -> stringResource(R.string.authentication_create_error_conflict)
        AppError.Data.NetworkType.NO_INTERNET -> stringResource(R.string.authentication_create_error_no_internet)
        AppError.Data.NetworkType.SERVER_ERROR,
        AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(R.string.authentication_create_error_server)
        else -> stringResource(R.string.authentication_create_error_unknown)
    }
    is AppError.Data.Local -> stringResource(R.string.authentication_create_error_unknown)
    is AppError.Auth -> stringResource(R.string.authentication_create_error_unknown)
    is AppError.Unknown -> stringResource(R.string.authentication_create_error_unknown)
    is AppError.ValidationError -> stringResource(R.string.authentication_create_error_unknown)
}

@PreviewLightDark
@Composable
private fun CreateAccountPanePreview() {
    ExtendedMaterialTheme {
        CreateAccountPane(
            state = CreateAccountUiState(),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun CreateAccountPanePreview_error() {
    ExtendedMaterialTheme {
        CreateAccountPane(
            state = CreateAccountUiState(
                error = AppError.Data.Network(
                    type = AppError.Data.NetworkType.UNAUTHORIZED,
                    message = "Invalid credentials"
                )
            ),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun CreateAccountPanePreview_awaitingVerification() {
    ExtendedMaterialTheme {
        CreateAccountPane(
            state = CreateAccountUiState(
                email = "ada@example.com",
                isAwaitingVerification = true,
                isVerificationResent = true,
            ),
            onIntent = {}
        )
    }
}
