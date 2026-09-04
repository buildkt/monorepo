package com.buildkt.habittracker.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.habittracker.domain.AppError

@MviScreen(
    uiState = AuthUiState::class,
    intent = AuthIntent::class,
)
@Composable
fun AuthPane(
    state: AuthUiState,
    onIntent: (AuthIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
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
                    text = if (state.isLoginMode) {
                        stringResource(R.string.habittracker_auth_login_welcome)
                    } else {
                        stringResource(R.string.habittracker_auth_signup_welcome)
                    },
                    style = TextStyle.Display
                )

                Text(
                    text = if (state.isLoginMode) {
                        stringResource(R.string.habittracker_auth_login_body)
                    } else {
                        stringResource(R.string.habittracker_auth_signup_body)
                    },
                    style = TextStyle.Body,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

                TextField(
                    enabled = !state.isLoading,
                    label = stringResource(R.string.habittracker_auth_email_label),
                    value = state.email,
                    onValueChange = { onIntent(AuthIntent.EmailChanged(email = it)) },
                    modifier = Modifier.fillMaxWidth(),
                )

                TextField(
                    enabled = !state.isLoading,
                    label = stringResource(R.string.habittracker_auth_password_label),
                    value = state.password,
                    onValueChange = { onIntent(AuthIntent.PasswordChanged(password = it)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                )

                if (state.error != null) {
                    Text(
                        text = stringResource(R.string.habittracker_auth_error_unknown),
                        style = TextStyle.Body,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(alignment = Alignment.Start)
                    )
                }

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

                Button(
                    onClick = { onIntent(AuthIntent.Submit) },
                    text = if (state.isLoginMode) {
                        stringResource(R.string.habittracker_auth_login_button)
                    } else {
                        stringResource(R.string.habittracker_auth_signup_button)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    isLoading = state.isLoading
                )

                Button(
                    onClick = { onIntent(AuthIntent.ToggleMode) },
                    text = if (state.isLoginMode) {
                        stringResource(R.string.habittracker_auth_toggle_signup)
                    } else {
                        stringResource(R.string.habittracker_auth_toggle_login)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading
                )
            }
        }
    )
}

@PreviewLightDark
@Composable
private fun AuthPanePreview() {
    ExtendedMaterialTheme {
        AuthPane(
            state = AuthUiState(),
            onIntent = {}
        )
    }
}
