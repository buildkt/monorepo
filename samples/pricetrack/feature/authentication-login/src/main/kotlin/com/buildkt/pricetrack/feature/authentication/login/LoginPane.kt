package com.buildkt.pricetrack.feature.authentication.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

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
    ScreenScaffold(
        modifier = modifier,
        title = "Login",
        isLoading = state.isLoading,
        content = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                OutlinedTextField(
                    value = state.email,
                    onValueChange = { onIntent(LoginIntent.OnEmailChanged(it)) },
                    label = { androidx.compose.material3.Text("Email") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
                OutlinedTextField(
                    value = state.password,
                    onValueChange = { onIntent(LoginIntent.OnPasswordChanged(it)) },
                    label = { androidx.compose.material3.Text("Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                if (state.error != null) {
                    Text(
                        text = state.error,
                        style = TextStyle.Body,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = MaterialTheme.spacers.small)
                    )
                }
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))
                Button(
                    onClick = { onIntent(LoginIntent.OnLoginClicked) },
                    text = "Login",
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isLoading && state.email.isNotBlank() && state.password.isNotBlank()
                )
                Button(
                    onClick = { onIntent(LoginIntent.OnCreateAccountClicked) },
                    text = "Don't have an account? Create one",
                    style = ButtonStyle.Text,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    )
}
