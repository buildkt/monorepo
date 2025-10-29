package com.fabrik.form.billinginfo.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.fabrik.design.DynamicLayout
import com.fabrik.design.component.*
import com.fabrik.design.theme.Theme
import com.fabrik.design.theme.spacers

@Composable
fun BillingInfoPane(
    state: BillingInfoUiState,
    onIntent: (BillingInfoIntent) -> Unit,
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Billing Information") }
) {
    if (state.error != null) {
        Snackbar { Text(state.error) }
    }

    DynamicLayout(
        screen = {
            Scaffold(
                topBar = topBar,
                modifier = modifier
            ) { contentPadding ->
                ContentBillingInfo(
                    modifier = Modifier
                        .padding(paddingValues = contentPadding)
                        .padding(horizontal = MaterialTheme.spacers.medium),
                    state = state,
                    onIntent = onIntent,
                )
            }
        },
        modal = {
            Modal(
                modifier = modifier,
                topBar = topBar,
            ) {
                ContentBillingInfo(
                    modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                    state = state,
                    onIntent = onIntent,
                )
            }
        }
    )
}

@Composable
private fun ContentBillingInfo(
    state: BillingInfoUiState,
    onIntent: (BillingInfoIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(state = rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
    ) {
        DecoratedTextField(
            label = { TextFieldLabel("First Name") },
            textField = {
                OutlinedTextField(
                    value = state.firstName,
                    onValueChange = { onIntent(BillingInfoIntent.FirstNameChanged(value = it)) },
                    isError = state.firstNameError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text = "John Alexander") },
                )
            },
            error = state.firstNameError?.let { { TextFieldError(it) } },
            isError = state.firstNameError != null,
        )

        DecoratedTextField(
            label = { TextFieldLabel("Last Name") },
            textField = {
                OutlinedTextField(
                    value = state.lastName,
                    onValueChange = { onIntent(BillingInfoIntent.LastNameChanged(it)) },
                    isError = state.lastNameError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text = "Doe") },
                )
            },
            error = state.lastNameError?.let { { TextFieldError(text = it) } },
            isError = state.lastNameError != null,
        )

        Button(
            onClick = { onIntent(BillingInfoIntent.CompleteAddressForm) },
            enabled = !state.isLoading,
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Save Billing Info")
            }
        }
    }
}

@Composable
@PreviewLightDark
private fun PreviewBillingInfoPane() {
    Theme {
        BillingInfoPane(
            topBar = { DynamicTopAppBar(title = "Billing Information") },
            state = BillingInfoUiState(),
            onIntent = { },
        )
    }
}