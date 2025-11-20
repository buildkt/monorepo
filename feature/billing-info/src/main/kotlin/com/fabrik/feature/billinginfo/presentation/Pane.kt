package com.fabrik.feature.billinginfo.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.fabrik.material3.component.AdaptivePane
import com.fabrik.material3.component.*
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.tokens.spacers
import com.fabrik.mvi.NavigablePane

@Composable
@NavigablePane(reducer = BuyerInfoReducer::class)
fun BuyerInfoPane(
    state: BuyerInfoUiState,
    onIntent: (BuyerInfoIntent) -> Unit,
    modifier: Modifier = Modifier,
    //topBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Buyer Information") }
) {
    AdaptivePane(
        scaffoldContent = {
            Scaffold(
                topBar = { DynamicTopAppBar(title = "Buyer Information") },
                modifier = modifier
            ) { contentPadding ->
                ContentBuyerInfo(
                    state = state,
                    onIntent = onIntent,
                    modifier = Modifier
                        .padding(paddingValues = contentPadding)
                        .padding(horizontal = MaterialTheme.spacers.medium),
                )
            }
        },
        modalContent = {
            Modal(
                modifier = modifier,
                topBar = { DynamicTopAppBar(title = "Buyer Information") },
            ) {
                ContentBuyerInfo(
                    state = state,
                    onIntent = onIntent,
                    modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                )
            }
        }
    )
}

@Composable
private fun ContentBuyerInfo(
    state: BuyerInfoUiState,
    onIntent: (BuyerInfoIntent) -> Unit,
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
                    onValueChange = { onIntent(BuyerInfoIntent.FirstNameChanged(value = it)) },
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
                    onValueChange = { onIntent(BuyerInfoIntent.LastNameChanged(it)) },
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
            onClick = { onIntent(BuyerInfoIntent.SaveBuyerInfo) },
            enabled = !state.isLoading,
        ) {
            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("Save")
        }
    }
}

@Composable
@PreviewLightDark
private fun PreviewBuyerInfoPane() {
    ExtendedMaterialTheme {
        BuyerInfoPane(
            // topBar = { DynamicTopAppBar(title = "Billing Information") },
            state = BuyerInfoUiState(),
            onIntent = { },
        )
    }
}