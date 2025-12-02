package com.buildkt.flow.account.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.components.TopAppBar
import com.buildkt.mvi.NavigableComposable

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@NavigableComposable(reducer = ProfileReducer::class)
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
                headlineContent = { Text(text = "My Profile", style = TextStyle.BodyLarge) },
                modifier = Modifier.clickable { onIntent(ProfileIntent.OnProfileTapped) }
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(text = "My Addresses", style = TextStyle.BodyLarge) },
                modifier = Modifier.clickable { onIntent(ProfileIntent.OnAddressesTapped) }
            )
            HorizontalDivider()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddressListPlaceholderPane(onAddNewAddress: () -> Unit) {
    Scaffold(
        topBar = { TopAppBar(title = "My Addresses") }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = onAddNewAddress, text = "Add New Address")
        }
    }
}