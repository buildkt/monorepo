package com.buildkt.feature.signup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@Composable
@MviScreen(
    uiState = SignupUiState::class,
    intent = SignUpIntent::class
)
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
        Text(text = "Signup", style = TextStyle.Headline)

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.large))

        TextField(
            label = "Username",
            supportingText = "Enter Your Username",
            value = state.username,
            onValueChange = { onIntent(SignUpIntent.UsernameChanged(value = it)) },
            errorText = state.usernameError,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

        TextField(
            label = "Email",
            supportingText = "Enter Your Email",
            value = state.email,
            onValueChange = { onIntent(SignUpIntent.EmailChanged(value = it)) },
            errorText = state.emailError,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

        TextField(
            label = "Phone number",
            supportingText = "Enter Your Phone Number",
            value = state.phoneNumber,
            onValueChange = { onIntent(SignUpIntent.PhoneNumberChanged(value = it)) },
            errorText = state.phoneNumberError,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

        TextField(
            label = "Password",
            supportingText = "Enter Your Password",
            value = state.password,
            onValueChange = { onIntent(SignUpIntent.PhoneNumberChanged(value = it)) },
            errorText = state.passwordError,
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = state.passwordVisualTransformation,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { onIntent(SignUpIntent.TogglePasswordVisibility) }) {
                    val icon = if (state.isPasswordVisible) {
                        Icons.Filled.VisibilityOff
                    } else {
                        Icons.Filled.Visibility
                    }
                    val description = if (state.isPasswordVisible) {
                        "Hide password"
                    } else {
                        "Show password"
                    }
                    Icon(imageVector = icon, contentDescription = description)
                }
            }
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.large))

        Button(
            onClick = { onIntent(SignUpIntent.SignupClicked) },
            enabled = state.isFormValid,
            modifier = Modifier.fillMaxWidth(),
            isLoading = state.isLoading,
            text = "Sign up"
        )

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
            Text(text = "Or", style = TextStyle.BodySubtle)
            HorizontalDivider(modifier = Modifier.weight(1f))
        }

        Button(
            onClick = { onIntent(SignUpIntent.LoginWithFacebookClicked) },
            modifier = Modifier.fillMaxWidth(),
            style = ButtonStyle.Text,
            text = "Login with Facebook"
        )

        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

        Button(
            onClick = { onIntent(SignUpIntent.LoginWithGoogleClicked) },
            modifier = Modifier.fillMaxWidth(),
            text = "Login with Google",
            style = ButtonStyle.Outlined,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SignupPanePreview() {
    ExtendedMaterialTheme {
        SignupPane(state = SignupUiState(), onIntent = {})
    }
}
