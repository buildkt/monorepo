package com.buildkt.pricetrack.feature.accountmenu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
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
    }

    ScreenScaffold(
        title = stringResource(id = R.string.pricetrack_account_menu_screen_title),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            if (state.isLoggedIn) {
                ListItem(
                    content = {
                        Text(
                            text = stringResource(id = R.string.pricetrack_account_menu_profile_item_label),
                            style = TextStyle.Body,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(id = R.string.pricetrack_account_menu_profile_item_description),
                            style = TextStyle.BodySubtle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    leadingContent = {
                        Icon(Icons.Outlined.Person, contentDescription = null)
                    },
                    trailingContent = {
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                    },
                    onClick = { onIntent(AccountMenuIntent.ViewProfileClicked) },
                )

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant,
                    modifier = Modifier.padding(start = 56.dp, end = 16.dp),
                )

                ListItem(
                    content = {
                        Text(
                            text = stringResource(id = R.string.pricetrack_account_menu_logout_button_label),
                            style = TextStyle.Body,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    leadingContent = {
                        Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null)
                    },
                    onClick = { onIntent(AccountMenuIntent.LogoutClicked) },
                )
            } else {
                ListItem(
                    content = {
                        Text(
                            text = stringResource(id = R.string.pricetrack_account_menu_login_button_label),
                            style = TextStyle.Body,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    leadingContent = {
                        Icon(Icons.AutoMirrored.Outlined.Login, contentDescription = null)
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
            state = AccountMenuUiState(isLoggedIn = true, userId = "user123"),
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
