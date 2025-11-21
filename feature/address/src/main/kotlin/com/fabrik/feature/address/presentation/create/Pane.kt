package com.fabrik.feature.address.presentation.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Business
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.components.Button
import com.fabrik.material3.components.Text
import com.fabrik.material3.components.TextField
import com.fabrik.material3.components.TextStyle
import com.fabrik.material3.components.TopAppBar
import com.fabrik.material3.tokens.spacers
import com.fabrik.mvi.NavigablePane

@Composable
@NavigablePane(reducer = AddressReducer::class)
fun AddressPane(
    state: AddressUiState,
    onIntent: (AddressIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = "Shipping Address",
                onBackClicked = { onIntent(AddressIntent.BackClicked) },
            )
        },
        content = { contentPadding ->
            ContentAddress(
                state = state,
                onIntent = onIntent,
                modifier = Modifier
                    .padding(paddingValues = contentPadding)
                    .padding(all = MaterialTheme.spacers.medium),
            )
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
        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(state = rememberScrollState()),
    ) {
        TextField(
            value = state.street,
            onValueChange = { onIntent(AddressIntent.StreetChanged(value = it)) },
            label = "Street and house number",
            supportingText = "e.g., Keizersgracht 42",
            errorText = state.streetError,
            leadingIcon = { Icon(imageVector = Icons.Outlined.Business, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            value = state.city,
            onValueChange = { onIntent(AddressIntent.CityChanged(value = it)) },
            label = "City",
            supportingText = "e.g., Amsterdam",
            errorText = state.cityError,
            leadingIcon = { Icon(imageVector = Icons.Outlined.LocationCity, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            value = state.zip,
            onValueChange = { onIntent(AddressIntent.ZipChanged(value = it)) },
            label = "ZIP code",
            supportingText = "e.g., 1015 CA",
            errorText = state.zipError,
            leadingIcon = { Icon(imageVector = Icons.Outlined.Map, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )

        TextField(
            value = state.country,
            onValueChange = { onIntent(AddressIntent.CountryChanged(value = it)) },
            label = "Country",
            supportingText = "e.g., Netherlands",
            errorText = state.countryError,
            leadingIcon = { Icon(imageVector = Icons.Outlined.Public, contentDescription = null) },
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = { onIntent(AddressIntent.SaveAddress) },
            enabled = state.isFormValid,
            isLoading = state.isLoading,
            text = "Save Address",
            modifier = Modifier.fillMaxWidth()
        )

        // Display a persistent error message at the bottom if the save action fails.
        if (state.saveErrorMessage != null) {
            Text(
                text = state.saveErrorMessage,
                style = TextStyle.BodySubtle,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true, name = "Address Pane")
@Composable
private fun PreviewAddressPane() {
    ExtendedMaterialTheme {
        AddressPane(
            state = AddressUiState(
                street = "Keizersgracht 42",
                city = "Amsterdam",
                isFormValid = true
            ),
            onIntent = { },
        )
    }
}

@Preview(showBackground = true, name = "Address Pane with Errors")
@Composable
private fun PreviewAddressPaneWithErrors() {
    ExtendedMaterialTheme {
        AddressPane(
            state = AddressUiState(
                street = "K",
                streetError = "Street name must be at least 3 characters.",
                zipError = "ZIP code cannot be empty.",
                saveErrorMessage = "A network error occurred. Please try again."
            ),
            onIntent = { },
        )
    }
}
