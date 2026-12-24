package com.buildkt.pricetrack.feature.authenticationpasswordforgot

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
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
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.pricetrack.domain.AppError

@MviScreen(
    uiState = ForgotPasswordUiState::class,
    intent = ForgotPasswordIntent::class,
)
@Composable
fun ForgotPasswordPane(
    state: ForgotPasswordUiState,
    onIntent: (ForgotPasswordIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        onBackClicked = { onIntent(ForgotPasswordIntent.NavigateBack) },
        content = {
            Column(
                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium)
            ) {
                if (state.isRequested) Requested(state, onIntent) else RequestForm(state, onIntent)
            }
        }
    )
}

@Composable
private fun RequestForm(state: ForgotPasswordUiState, onIntent: (ForgotPasswordIntent) -> Unit) {
    Text(
        text = stringResource(R.string.authentication_password_forgot_headline),
        style = TextStyle.Display,
        maxLines = 2,
    )
    Text(text = stringResource(R.string.authentication_password_forgot_body), maxLines = 3)
    TextField(
        enabled = !state.isLoading,
        label = stringResource(R.string.authentication_password_forgot_email_label),
        value = state.email,
        onValueChange = { onIntent(ForgotPasswordIntent.EmailChanged(it)) },
        errorText = state.error?.asString(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentType = ContentType.EmailAddress },
    )
    Button(
        onClick = { onIntent(ForgotPasswordIntent.RequestReset) },
        text = stringResource(R.string.authentication_password_forgot_send_button),
        modifier = Modifier.fillMaxWidth(),
        isLoading = state.isLoading,
        enabled = state.canRequest,
    )
}

@Composable
private fun Requested(state: ForgotPasswordUiState, onIntent: (ForgotPasswordIntent) -> Unit) {
    Text(
        text = stringResource(R.string.authentication_password_forgot_requested_headline),
        style = TextStyle.Display,
        maxLines = 2,
    )
    Text(text = stringResource(R.string.authentication_password_forgot_requested_body, state.email), maxLines = 5)
    Button(
        onClick = { onIntent(ForgotPasswordIntent.NavigateBack) },
        text = stringResource(R.string.authentication_password_forgot_back_button),
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun AppError.asString(): String = stringResource(
    if (this is AppError.Data.Network && type == AppError.Data.NetworkType.NO_INTERNET) {
        R.string.authentication_password_forgot_error_no_internet
    } else {
        R.string.authentication_password_forgot_error_unknown
    }
)

@PreviewLightDark
@Composable
private fun ForgotPasswordPanePreview() {
    ExtendedMaterialTheme {
        ForgotPasswordPane(state = ForgotPasswordUiState(email = "ada@example.com"), onIntent = {})
    }
}

@PreviewLightDark
@Composable
private fun ForgotPasswordPanePreview_requested() {
    ExtendedMaterialTheme {
        ForgotPasswordPane(
            state = ForgotPasswordUiState(email = "ada@example.com", isRequested = true),
            onIntent = {}
        )
    }
}
