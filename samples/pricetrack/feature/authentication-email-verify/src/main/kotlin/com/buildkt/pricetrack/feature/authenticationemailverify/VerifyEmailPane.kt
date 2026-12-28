package com.buildkt.pricetrack.feature.authenticationemailverify

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.pricetrack.domain.AppError

@MviScreen(
    uiState = VerifyEmailUiState::class,
    intent = VerifyEmailIntent::class,
)
@Composable
fun VerifyEmailPane(
    state: VerifyEmailUiState,
    onIntent: (VerifyEmailIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument token: String = "",
) {
    LaunchedEffect(token) { onIntent(VerifyEmailIntent.Verify(token)) }

    ScreenScaffold(
        modifier = modifier,
        isLoading = state.error == null,
        onBackClicked = { onIntent(VerifyEmailIntent.NavigateToLogin) },
        content = {
            Column(
                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium)
            ) {
                Text(
                    text = stringResource(R.string.authentication_email_verify_failed_headline),
                    style = TextStyle.Display,
                    maxLines = 2,
                )
                Text(
                    text = stringResource(
                        if (state.isLinkExpired) {
                            R.string.authentication_email_verify_error_link_expired
                        } else {
                            R.string.authentication_email_verify_error_unknown
                        }
                    ),
                    maxLines = 4,
                )
                if (state.isLinkExpired) {
                    Button(
                        onClick = { onIntent(VerifyEmailIntent.NavigateToLogin) },
                        text = stringResource(R.string.authentication_email_verify_login_button),
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Button(
                        onClick = { onIntent(VerifyEmailIntent.Retry(token)) },
                        text = stringResource(R.string.authentication_email_verify_retry_button),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    )
}

@PreviewLightDark
@Composable
private fun VerifyEmailPanePreview_expired() {
    ExtendedMaterialTheme {
        VerifyEmailPane(
            state = VerifyEmailUiState(isStarted = true, error = AppError.Auth(AppError.AuthType.LINK_EXPIRED)),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun VerifyEmailPanePreview_error() {
    ExtendedMaterialTheme {
        VerifyEmailPane(
            state = VerifyEmailUiState(
                isStarted = true,
                error = AppError.Data.Network(AppError.Data.NetworkType.NO_INTERNET),
            ),
            onIntent = {}
        )
    }
}
