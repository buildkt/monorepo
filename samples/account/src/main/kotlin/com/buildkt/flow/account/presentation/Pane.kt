package com.buildkt.flow.account.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TopAppBar
import com.buildkt.mvi.MviScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@MviScreen(
    uiState = ProfileUiState::class,
    intent = ProfileIntent::class
)
fun ProfilePane(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = "Account") },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            ListItem(
                headlineContent = { Text(text = "My Profile") },
                modifier = Modifier.clickable { onIntent(ProfileIntent.OnProfileTapped) }
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(text = "My Addresses") },
                modifier = Modifier.clickable { onIntent(ProfileIntent.OnAddressesTapped) }
            )
            HorizontalDivider()
        }
    }
}
