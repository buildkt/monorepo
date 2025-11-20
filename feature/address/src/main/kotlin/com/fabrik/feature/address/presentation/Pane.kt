package com.fabrik.feature.address.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.fabrik.material3.components.AdaptivePane
import com.fabrik.material3.components.Button
import com.fabrik.material3.components.TextField
import com.fabrik.material3.components.TopAppBar
import com.fabrik.material3.components.Modal
import com.fabrik.material3.components.Text
import com.fabrik.material3.components.TextStyle
import com.fabrik.material3.tokens.spacers
import com.fabrik.mvi.NavigablePane

@Composable
@NavigablePane(reducer = AddressReducer::class)
fun AddressPane(
    state: AddressUiState,
    onIntent: (AddressIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    AdaptivePane(
        scaffoldContent = {
            Scaffold(topBar = { TopAppBar(title = "Address") }, modifier = modifier) { contentPadding ->
                ContentAddress(
                    state = state,
                    onIntent = onIntent,
                    modifier = Modifier
                        .padding(paddingValues = contentPadding)
                        .padding(horizontal = MaterialTheme.spacers.medium),
                )
            }
        },
        modalContent = {
            Modal(modifier = modifier, topBar = { TopAppBar(title = "Address") }) {
                ContentAddress(
                    state = state,
                    onIntent = onIntent,
                    modifier = Modifier
                        .padding(all = MaterialTheme.spacers.medium),
                )
            }
        }
    )
}

@Composable
private fun ContentAddress(
    state: AddressUiState,
    onIntent: (AddressIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(state = rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
    ) {
        TextField(
            label = "Street name",
            supportingText = "123, Fake street",
            value = state.street,
            onValueChange = { onIntent(AddressIntent.StreetChanged(value = it)) },
            errorText = state.streetError,
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            label = "City",
            supportingText = "Amsterdam",
            value = state.city,
            onValueChange = { onIntent(AddressIntent.CityChanged(value = it)) },
            errorText = state.cityError,
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            label = "ZIP code",
            supportingText = "1507 JZ",
            value = state.zip,
            onValueChange = { onIntent(AddressIntent.ZipChanged(value = it)) },
            errorText = state.zipError,
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            label = "Country",
            supportingText = "The Netherlands",
            value = state.country,
            onValueChange = { onIntent(AddressIntent.CountryChanged(value = it)) },
            errorText = state.countryError,
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { onIntent(AddressIntent.SaveAddress) },
            enabled = state.isFormValid,
            isLoading = state.isLoading,
            text = "Save",
        )

        if (state.saveErrorMessage != null) {
            Text(text = state.saveErrorMessage, style = TextStyle.Subtle, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
@PreviewLightDark
private fun PreviewAddressPane() {
    MaterialTheme {
        AddressPane(
            // topBar = { DynamicTopAppBar(title = "Address") },
            state = AddressUiState(),
            onIntent = { },
        )
    }
}
