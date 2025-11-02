package com.fabrik.flow.account.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.flow.account.presentation.AccountIntent.OnAddressesTapped
import com.fabrik.flow.account.presentation.AccountIntent.OnProfileTapped

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountPane(
    state: AccountUiState,
    onIntent: (AccountIntent) -> Unit,
    topBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Account") }
) {
    Scaffold(
        topBar = topBar,
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            ListItem(
                headlineContent = { Text("My Profile") },
                modifier = Modifier.clickable { onIntent(OnProfileTapped) }
            )
            Divider()
            ListItem(
                headlineContent = { Text("My Addresses") },
                modifier = Modifier.clickable { onIntent(OnAddressesTapped) }
            )
            Divider()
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
            Button(onClick = onAddNewAddress) {
                Text("Add New Address")
            }
        }
    }
}