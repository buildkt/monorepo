package com.buildkt.pricetrack.feature.accountmenu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@Composable
@MviScreen(
    uiState = AccountMenuUiState::class,
    intent = AccountMenuIntent::class
)
fun AccountMenuPane(
    state: AccountMenuUiState,
    onIntent: (AccountMenuIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        onIntent(AccountMenuIntent.LoadAccountInfo)
        onIntent(AccountMenuIntent.LoadBiometricSettings)
    }

    ScreenScaffold(
        title = stringResource(id = R.string.pricetrack_account_menu_screen_title),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(all = MaterialTheme.spacers.medium)
        ) {
            if (state.isLoggedIn) {
                ListItem(
                    firstLine = stringResource(id = R.string.pricetrack_account_menu_profile_item_label),
                    secondLine = stringResource(id = R.string.pricetrack_account_menu_profile_item_description),
                    leadingContent = { Icon(imageVector = Icons.Outlined.Person, contentDescription = null) },
                    trailingContent = { Icon(imageVector = Icons.Outlined.ChevronRight, contentDescription = null) },
                    onClick = { onIntent(AccountMenuIntent.ViewProfileClicked) },
                )

                ListItem(
                    firstLine = stringResource(id = R.string.pricetrack_account_menu_biometric_item_label),
                    secondLine = stringResource(id = R.string.pricetrack_account_menu_biometric_item_description),
                    leadingContent = { Icon(imageVector = Icons.Outlined.Fingerprint, contentDescription = null) },
                    trailingContent = {
                        Switch(
                            checked = state.isBiometricEnabled,
                            onCheckedChange = { onIntent(AccountMenuIntent.SetBiometricEnabled(enabled = it)) }
                        )
                    }
                )

                ListItem(
                    headlineContent = {
                        Text(
                            text = stringResource(id = R.string.pricetrack_account_menu_logout_button_label),
                            style = TextStyle.Body,
                            color = MaterialTheme.colorScheme.error,
                        )
                    },
                    leadingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            tint = MaterialTheme.colorScheme.error,
                            contentDescription = null
                        )
                    },
                    onClick = { onIntent(AccountMenuIntent.LogoutClicked) },
                )
            } else {
                ListItem(
                    firstLine = stringResource(id = R.string.pricetrack_account_menu_login_button_label),
                    leadingContent = {
                        Icon(imageVector = Icons.AutoMirrored.Outlined.Login, contentDescription = null)
                    },
                    onClick = { onIntent(AccountMenuIntent.LoginClicked) },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun AccountMenuPanePreview_LoggedIn() {
    ExtendedMaterialTheme {
        AccountMenuPane(
            state = AccountMenuUiState(isLoggedIn = true),
            onIntent = {}
        )
    }
}

@PreviewLightDark
@Composable
private fun AccountMenuPanePreview_LoggedOut() {
    ExtendedMaterialTheme {
        AccountMenuPane(
            state = AccountMenuUiState(isLoggedIn = false),
            onIntent = {}
        )
    }
}
