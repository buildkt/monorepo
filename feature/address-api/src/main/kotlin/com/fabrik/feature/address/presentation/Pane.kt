package com.fabrik.feature.address.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.fabrik.design.DynamicLayout
import com.fabrik.design.component.DecoratedTextField
import com.fabrik.design.component.DynamicTopAppBar
import com.fabrik.design.component.Modal
import com.fabrik.design.component.TextFieldError
import com.fabrik.design.component.TextFieldLabel
import com.fabrik.design.theme.spacers
import com.fabrik.feature.address.presentation.AddressIntent.CityChanged
import com.fabrik.feature.address.presentation.AddressIntent.CountryChanged
import com.fabrik.feature.address.presentation.AddressIntent.StreetChanged
import com.fabrik.feature.address.presentation.AddressIntent.SaveAddress
import com.fabrik.feature.address.presentation.AddressIntent.ZipChanged

@Composable
fun AddressPane(
    state: AddressUiState,
    onIntent: (AddressIntent) -> Unit,
    modifier: Modifier = Modifier,
    topBar: @Composable () -> Unit = { DynamicTopAppBar(title = "Address") },
) {
    DynamicLayout(
        screen = {
            Scaffold(
                topBar = topBar,
                modifier = modifier
            ) { contentPadding ->
                ContentAddress(
                    state = state,
                    onIntent = onIntent,
                    modifier = Modifier
                        .padding(paddingValues = contentPadding)
                        .padding(horizontal = MaterialTheme.spacers.medium),
                )
            }
        },
        modal = {
            Modal(
                modifier = modifier,
                topBar = topBar,
            ) {
                ContentAddress(
                    state = state,
                    onIntent = onIntent,
                    modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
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
        DecoratedTextField(
            label = { TextFieldLabel(text = "Street name") },
            textField = {
                OutlinedTextField(
                    value = state.street,
                    onValueChange = { onIntent(StreetChanged(value = it)) },
                    isError = state.streetError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text = "123, Fake street") },
                )
            },
            error = state.streetError?.let { { TextFieldError(text = it) } },
        )

        DecoratedTextField(
            label = { TextFieldLabel(text = "City") },
            textField = {
                OutlinedTextField(
                    value = state.city,
                    onValueChange = { onIntent(CityChanged(value = it)) },
                    isError = state.cityError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text = "Amsterdam") },
                )
            },
            error = state.cityError?.let { { TextFieldError(text = it) } },
        )

        DecoratedTextField(
            label = { TextFieldLabel(text = "ZIP code") },
            textField = {
                OutlinedTextField(
                    value = state.zip,
                    onValueChange = { onIntent(ZipChanged(value = it)) },
                    isError = state.zipError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text = "1507 JZ") },
                )
            },
            error = state.zipError?.let { { TextFieldError(text = it) } },
        )

        DecoratedTextField(
            label = { TextFieldLabel(text = "Country") },
            textField = {
                OutlinedTextField(
                    value = state.country,
                    onValueChange = { onIntent(CountryChanged(value = it)) },
                    isError = state.countryError != null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text(text = "The Netherlands") },
                )
            },
            error = state.countryError?.let { { TextFieldError(text = it) } },
        )

        Button(
            onClick = { onIntent(SaveAddress) },
            enabled = state.isFormValid && !state.isLoading,
        ) {
            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("Save")
        }

        if (state.saveErrorMessage != null) {
            Text(text = state.saveErrorMessage, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
@PreviewLightDark
private fun PreviewAddressPane() {
    MaterialTheme {
        AddressPane(
            topBar = { DynamicTopAppBar(title = "Address") },
            state = AddressUiState(),
            onIntent = { },
        )
    }
}
