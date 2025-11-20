package com.fabrik.feature.billinginfo.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.fabrik.material3.components.AdaptivePane
import com.fabrik.material3.components.*
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.tokens.spacers
import com.fabrik.mvi.NavigablePane

@Composable
@NavigablePane(reducer = BuyerInfoReducer::class)
fun BuyerInfoPane(
    state: BuyerInfoUiState,
    onIntent: (BuyerInfoIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AdaptivePane(
        scaffoldContent = {
            Scaffold(
                topBar = { TopAppBar(title = "Buyer Information") },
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
                topBar = { TopAppBar(title = "Buyer Information") },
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
        TextField(
            label = "First Name",
            supportingText = "Ex. John Alexander",
            value = state.firstName,
            onValueChange = { onIntent(BuyerInfoIntent.FirstNameChanged(value = it)) },
            errorText = state.firstNameError,
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            label = "Last Name",
            supportingText = "Ex. Doe",
            value = state.lastName,
            onValueChange = { onIntent(BuyerInfoIntent.LastNameChanged(value = it)) },
            errorText = state.lastNameError,
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { onIntent(BuyerInfoIntent.SaveBuyerInfo) },
            enabled = !state.isLoading,
            isLoading = state.isLoading,
            text = "Save"
        )
    }
}

@Composable
@PreviewLightDark
private fun PreviewBuyerInfoPane() = ExtendedMaterialTheme {
    BuyerInfoPane(
        state = BuyerInfoUiState(),
        onIntent = { },
    )
}