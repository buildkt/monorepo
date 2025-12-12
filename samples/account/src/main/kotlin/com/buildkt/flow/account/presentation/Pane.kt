package com.buildkt.flow.account.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.mvi.MviScreen

@Composable
@MviScreen(
    uiState = ProfileUiState::class,
    intent = ProfileIntent::class
)
fun ProfilePane(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    ScreenScaffold(
        title = "Account",
        modifier = modifier
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            ListItem(
                content = {
                    Text(
                        text = "My Profile",
                        style = TextStyle.Body,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Edit your profile information",
                        style = TextStyle.BodySubtle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                leadingContent = {
                    Icon(Icons.Outlined.Person, contentDescription = "My Profile")
                },
                trailingContent = {
                    Icon(Icons.Outlined.ChevronRight, contentDescription = null)
                },
                onClick = { onIntent(ProfileIntent.OnProfileTapped)},
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(start = 56.dp, end = 16.dp),
            )

            ListItem(
                content = {
                    Text(
                        text = "My Addresses",
                        style = TextStyle.Body,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Review and edit your addresses",
                        style = TextStyle.BodySubtle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                leadingContent = {
                    Icon(imageVector = Icons.Outlined.Home, contentDescription = "My Addresses")
                },
                trailingContent = {
                    Icon(imageVector = Icons.Outlined.ChevronRight, contentDescription = null)
                },
                onClick = { onIntent(ProfileIntent.OnAddressesTapped)},
            )

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(start = 56.dp, end = 16.dp),
            )
        }
    }
}
