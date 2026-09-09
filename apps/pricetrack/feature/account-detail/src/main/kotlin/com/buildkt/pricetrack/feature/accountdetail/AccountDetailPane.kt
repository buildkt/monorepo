package com.buildkt.pricetrack.feature.accountdetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.HorizontalDivider
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.pricetrack.domain.AppError

@Composable
@MviScreen(
    uiState = AccountDetailUiState::class,
    intent = AccountDetailIntent::class
)
fun AccountDetailPane(
    state: AccountDetailUiState,
    onIntent: (AccountDetailIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        onIntent(AccountDetailIntent.LoadAccountDetail)
    }

    ScreenScaffold(
        title = stringResource(id = R.string.pricetrack_account_detail_screen_title),
        onBackClicked = { onIntent(AccountDetailIntent.NavigateBack) },
        isLoading = state.isLoading,
        modifier = modifier
    ) {
        if (state.loadError != null) {
            Text(
                text = state.loadError.asString(),
                style = TextStyle.Body,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(MaterialTheme.spacers.medium)
            )
        } else if (!state.isLoading && state.userId.isNotEmpty()) {
            AccountDetailContent(
                state = state,
                modifier = Modifier.padding(MaterialTheme.spacers.medium)
            )
        }
    }
}

/**
 * Resolves [AppError] into a user-friendly string for the Account Detail screen.
 */
@Composable
private fun AppError.asString(): String {
    return when (this) {
        is AppError.Data.Network -> when (type) {
            AppError.Data.NetworkType.NO_INTERNET -> stringResource(
                R.string.pricetrack_account_detail_error_no_internet
            )
            AppError.Data.NetworkType.SERVER_ERROR,
            AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(
                R.string.pricetrack_account_detail_error_server
            )
            else -> message ?: stringResource(R.string.pricetrack_account_detail_error_unknown)
        }
        is AppError.Data.Local -> stringResource(R.string.pricetrack_account_detail_error_unknown)
        is AppError.Auth -> stringResource(R.string.pricetrack_account_detail_error_unknown)
        is AppError.Unknown -> stringResource(R.string.pricetrack_account_detail_error_unknown)
        is AppError.ValidationError -> stringResource(R.string.pricetrack_account_detail_error_unknown)
    }
}

@Composable
private fun AccountDetailContent(
    state: AccountDetailUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        ListItem(
            firstLine = stringResource(id = R.string.pricetrack_account_detail_user_id_label),
            secondLine = state.userId,
            modifier = modifier,
        )
        state.email?.let { email ->
            HorizontalDivider()

            ListItem(
                firstLine = stringResource(id = R.string.pricetrack_account_detail_email_label),
                secondLine = email,
                modifier = modifier
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun AccountDetailPanePreview_Success() {
    ExtendedMaterialTheme {
        AccountDetailPane(
            state = AccountDetailUiState(userId = "user123", email = "user@example.com"),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun AccountDetailPanePreview_Loading() {
    ExtendedMaterialTheme {
        AccountDetailPane(
            state = AccountDetailUiState(isLoading = true),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun AccountDetailPanePreview_Error() {
    ExtendedMaterialTheme {
        AccountDetailPane(
            state = AccountDetailUiState(
                loadError = AppError.Unknown(throwable = Throwable("Something went wrong"))
            ),
            onIntent = {}
        )
    }
}
