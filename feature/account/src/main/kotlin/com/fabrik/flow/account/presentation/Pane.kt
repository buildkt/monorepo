package com.fabrik.flow.account.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.fabrik.material3.components.Button
import com.fabrik.material3.components.DynamicTopAppBar
import com.fabrik.mvi.NavigablePane

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@NavigablePane(reducer = ProfileReducer::class)
fun ProfilePane(
    state: ProfileUiState,
    onIntent: (ProfileIntent) -> Unit,
//    topBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Account") }
) {
    Scaffold(
        topBar = { DynamicTopAppBar(title = "Account") },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            ListItem(
                headlineContent = { Text("My Profile") },
                modifier = Modifier.clickable { onIntent(ProfileIntent.OnProfileTapped) }
            )
            HorizontalDivider()
            ListItem(
                headlineContent = { Text("My Addresses") },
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
        topBar = { DynamicTopAppBar(title = "My Addresses") }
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