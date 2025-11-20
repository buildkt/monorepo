package com.fabrik.feature.signup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.fabrik.material3.component.DecoratedTextField
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.tokens.spacers
import com.fabrik.mvi.NavigablePane

@Composable
@NavigablePane(reducer = SignupReducer::class)
fun SignupPane(
    state: SignupUiState,
    onIntent: (SignUpIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(MaterialTheme.spacers.large)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Signup", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.large))

        DecoratedTextField(
            textField = {
                OutlinedTextField(
                    value = state.username,
                    onValueChange = { onIntent(SignUpIntent.UsernameChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter Your Username") },
                    isError = state.usernameError != null,
                    singleLine = true
                )
            },
            error = state.usernameError?.let { { Text(it) } }
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

        DecoratedTextField(
            textField = {
                OutlinedTextField(
                    value = state.email,
                    onValueChange = { onIntent(SignUpIntent.EmailChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter Your Email") },
                    isError = state.emailError != null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
            },
            error = state.emailError?.let { { Text(it) } }
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

        DecoratedTextField(
            textField = {
                OutlinedTextField(
                    value = state.phoneNumber,
                    onValueChange = { onIntent(SignUpIntent.PhoneNumberChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter Your Phone Number") },
                    isError = state.phoneNumberError != null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
            },
            error = state.phoneNumberError?.let { { Text(it) } }
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

        DecoratedTextField(
            textField = {
                OutlinedTextField(
                    value = state.password,
                    onValueChange = { onIntent(SignUpIntent.PasswordChanged(it)) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Enter Your Password") },
                    isError = state.passwordError != null,
                    singleLine = true,
                    visualTransformation = state.passwordVisualTransformation,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { onIntent(SignUpIntent.TogglePasswordVisibility) }) {
                            Icon(
                                imageVector = if (state.isPasswordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (state.isPasswordVisible) "Hide password" else "Show password"
                            )
                        }
                    }
                )
            },
            error = state.passwordError?.let { { Text(it) } }
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.large))

        Button(
            onClick = { onIntent(SignUpIntent.SignupClicked) },
            enabled = state.isFormValid && !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Signup")
            }
        }

        if (state.signupError != null) {
            Text(
                text = state.signupError,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = MaterialTheme.spacers.small)
            )
        }

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

        val annotatedString = buildAnnotatedString {
            append("Already have an account? ")
            pushStringAnnotation(tag = "LOGIN", annotation = "LOGIN")
            withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)) {
                append("Login")
            }
            pop()
        }

        ClickableText(
            text = annotatedString,
            onClick = { offset ->
                annotatedString.getStringAnnotations(tag = "LOGIN", start = offset, end = offset)
                    .firstOrNull()?.let {
                        onIntent(SignUpIntent.NavigateToLogin)
                    }
            }
        )

        Row(
            modifier = Modifier.padding(vertical = MaterialTheme.spacers.large),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            Text("Or", style = MaterialTheme.typography.bodySmall)
            HorizontalDivider(modifier = Modifier.weight(1f))
        }

        Button(
            onClick = { onIntent(SignUpIntent.LoginWithFacebookClicked) },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1877F2))
        ) {
            // In a real app, you'd use the Facebook icon drawable
            Text("Login with Facebook")
        }

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

        OutlinedButton(
            onClick = { onIntent(SignUpIntent.LoginWithGoogleClicked) },
            modifier = Modifier.fillMaxWidth()
        ) {
            // In a real app, you'd use the Google icon drawable
            Text("Login with Google")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SignupPanePreview() {
    ExtendedMaterialTheme {
        SignupPane(state = SignupUiState(), onIntent = {})
    }
}
