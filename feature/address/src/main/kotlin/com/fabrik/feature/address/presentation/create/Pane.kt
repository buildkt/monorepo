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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.components.Button
import com.fabrik.material3.components.ScreenScaffold
import com.fabrik.material3.components.Text
import com.fabrik.material3.components.TextField
import com.fabrik.material3.components.TextStyle
import com.fabrik.material3.tokens.spacers
import com.fabrik.mvi.NavigablePane
import com.fabrik.mvi.android.CollectUiEvents
import com.fabrik.mvi.android.UiEvent
import kotlinx.coroutines.flow.SharedFlow

@Composable
@NavigablePane(reducer = AddressReducer::class)
fun CreateAddressPane(
    state: AddressUiState,
    onIntent: (intent: AddressIntent) -> Unit,
    uiEvents: SharedFlow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "New Address",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(AddressIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        bottomBar = {
            Button(
                onClick = { onIntent(AddressIntent.SaveAddress) },
                enabled = state.isFormValid,
                isLoading = false, // TODO
                text = "Save Address",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacers.medium)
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
// @NavigablePane(reducer = AddressReducer::class)
fun UpdateAddressPane(
    addressId: Long,
    state: AddressUiState,
    onIntent: (AddressIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(addressId) {
        onIntent(AddressIntent.LoadAddress(addressId))
    }

    ScreenScaffold(
        modifier = modifier,
        title = "Edit Address",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(AddressIntent.BackClicked) },
        bottomBar = {
            Button(
                onClick = { onIntent(AddressIntent.SaveAddress) },
                enabled = state.isFormValid,
                isLoading = false, // TODO
                text = "Update Address",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacers.medium)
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

        if (state.saveErrorMessage != null) {
            Text(
                text = state.saveErrorMessage,
                style = TextStyle.BodySubtle,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(name = "Create Address Pane")
@Composable
private fun PreviewCreateAddressPane() {
    ExtendedMaterialTheme {
//        CompositionLocalProvider(
//            LocalPaneScaffold provides { title, onBackClicked, content ->
//                ScreenScaffold(title = title, onBackClicked = onBackClicked, content = content)
//            }
//        ) {
//        CreateAddressPane(state = AddressUiState(), onIntent = { },)
//        }
    }
}

@Preview(name = "Edit Address Pane")
@Composable
private fun PreviewEditAddressPane() {
    ExtendedMaterialTheme {
        UpdateAddressPane(
            addressId = 123,
            state = AddressUiState(
                addressId = 123,
                street = "Keizersgracht 42",
                city = "Amsterdam",
                zip = "1015 CA",
                country = "Netherlands"
            ),
            onIntent = { },
        )
    }
}
