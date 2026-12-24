package com.buildkt.pricetrack.feature.authenticationpasswordreset

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.pricetrack.domain.AppError

@MviScreen(
    uiState = ResetPasswordUiState::class,
    intent = ResetPasswordIntent::class,
)
@Composable
fun ResetPasswordPane(
    state: ResetPasswordUiState,
    onIntent: (ResetPasswordIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument token: String = "",
) {
    ScreenScaffold(
        modifier = modifier,
        onBackClicked = { onIntent(ResetPasswordIntent.NavigateToLogin) },
        content = {
            Column(
                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium)
            ) {
                if (state.isSaved) Saved(onIntent) else PasswordForm(state, token, onIntent)
            }
        }
    )
}

@Composable
private fun PasswordForm(state: ResetPasswordUiState, token: String, onIntent: (ResetPasswordIntent) -> Unit) {
    Text(
        text = stringResource(R.string.authentication_password_reset_headline),
        style = TextStyle.Display,
        maxLines = 2,
    )
    TextField(
        enabled = !state.isLoading,
        label = stringResource(R.string.authentication_password_reset_password_label),
        supportingText = stringResource(R.string.authentication_password_reset_password_supporting_text),
        value = state.password,
        onValueChange = { onIntent(ResetPasswordIntent.PasswordChanged(it)) },
        errorText = state.error?.asString(),
        visualTransformation = state.passwordVisualTransformation,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        trailingIcon = {
            IconButton(onClick = { onIntent(ResetPasswordIntent.TogglePasswordVisibility) }) {
                Icon(
                    imageVector = when {
                        state.isPasswordVisible -> Icons.Default.VisibilityOff
                        else -> Icons.Default.Visibility
                    },
                    contentDescription = stringResource(
                        if (state.isPasswordVisible) {
                            R.string.authentication_password_reset_hide_password_content_description
                        } else {
                            R.string.authentication_password_reset_show_password_content_description
                        }
                    ),
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentType = ContentType.NewPassword },
    )
    if (state.isLinkExpired) {
        Button(
            onClick = { onIntent(ResetPasswordIntent.NavigateToForgotPassword) },
            text = stringResource(R.string.authentication_password_reset_new_link_button),
            modifier = Modifier.fillMaxWidth(),
        )
    } else {
        Button(
            onClick = { onIntent(ResetPasswordIntent.SavePassword(token)) },
            text = stringResource(R.string.authentication_password_reset_save_button),
            modifier = Modifier.fillMaxWidth(),
            isLoading = state.isLoading,
            enabled = state.canSave,
        )
    }
}

@Composable
private fun Saved(onIntent: (ResetPasswordIntent) -> Unit) {
    Text(
        text = stringResource(R.string.authentication_password_reset_saved_headline),
        style = TextStyle.Display,
        maxLines = 2,
    )
    Text(text = stringResource(R.string.authentication_password_reset_saved_body), maxLines = 3)
    Button(
        onClick = { onIntent(ResetPasswordIntent.NavigateToLogin) },
        text = stringResource(R.string.authentication_password_reset_login_button),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun AppError.asString(): String = stringResource(
    when {
        this is AppError.Auth && type == AppError.AuthType.LINK_EXPIRED ->
            R.string.authentication_password_reset_error_link_expired
        this is AppError.Data.Network && type == AppError.Data.NetworkType.NO_INTERNET ->
            R.string.authentication_password_reset_error_no_internet
        else -> R.string.authentication_password_reset_error_unknown
    }
)

@PreviewLightDark
@Composable
private fun ResetPasswordPanePreview() {
    ExtendedMaterialTheme {
        ResetPasswordPane(state = ResetPasswordUiState(password = "password"), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun ResetPasswordPanePreview_expired() {
    ExtendedMaterialTheme {
        ResetPasswordPane(
            state = ResetPasswordUiState(
                password = "password",
                error = AppError.Auth(AppError.AuthType.LINK_EXPIRED),
            ),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun ResetPasswordPanePreview_saved() {
    ExtendedMaterialTheme {
        ResetPasswordPane(state = ResetPasswordUiState(isSaved = true), onIntent = {})
    }
}
