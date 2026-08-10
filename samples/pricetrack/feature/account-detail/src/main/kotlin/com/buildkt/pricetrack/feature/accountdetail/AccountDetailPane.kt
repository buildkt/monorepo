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
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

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
        title = stringResource(id = R.string.account_detail_title),
        onBackClicked = { onIntent(AccountDetailIntent.NavigateBack) },
        isLoading = state is AccountDetailUiState.Loading,
        modifier = modifier
    ) {
        when (state) {
            AccountDetailUiState.Loading -> {
                // Content is usually hidden or shows a placeholder when loading
            }
            is AccountDetailUiState.Success -> {
                AccountDetailContent(
                    state = state,
                    modifier = Modifier.padding(MaterialTheme.spacers.medium)
                )
            }
            is AccountDetailUiState.Error -> {
                Text(
                    text = state.message,
                    style = TextStyle.Body,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(MaterialTheme.spacers.medium)
                )
            }
        }
    }
}

@Composable
private fun AccountDetailContent(
    state: AccountDetailUiState.Success,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        Text(
            text = stringResource(id = R.string.account_detail_user_id_label),
            style = TextStyle.BodySubtle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = state.userId,
            style = TextStyle.Body,
            color = MaterialTheme.colorScheme.onSurface,
        )

        // Add more fields if needed
    }
}

@PreviewLightDark
@Composable
private fun AccountDetailPanePreview_Success() {
    ExtendedMaterialTheme {
        AccountDetailPane(
            state = AccountDetailUiState.Success(userId = "user123", email = "user@example.com"),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun AccountDetailPanePreview_Loading() {
    ExtendedMaterialTheme {
        AccountDetailPane(
            state = AccountDetailUiState.Loading,
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun AccountDetailPanePreview_Error() {
    ExtendedMaterialTheme {
        AccountDetailPane(
            state = AccountDetailUiState.Error(message = "Something went wrong"),
            onIntent = {}
        )
    }
}
