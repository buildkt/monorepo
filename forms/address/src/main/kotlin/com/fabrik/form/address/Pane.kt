
package com.fabrik.form.address

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddressPane(
    state: AddressUiState,
    onNameChanged: (String) -> Unit,
    onStreetChanged: (String) -> Unit,
    onCityChanged: (String) -> Unit,
    onZipChanged: (String) -> Unit,
    onCountryChanged: (String) -> Unit,
    onSubmit: () -> Unit
) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = state.name, onValueChange = onNameChanged, label = { Text("Name") }, isError = state.nameError != null)
        if (state.nameError != null) Text(state.nameError, color = MaterialTheme.colorScheme.error)

        OutlinedTextField(value = state.street, onValueChange = onStreetChanged, label = { Text("Street") }, isError = state.streetError != null)
        if (state.streetError != null) Text(state.streetError, color = MaterialTheme.colorScheme.error)

        OutlinedTextField(value = state.city, onValueChange = onCityChanged, label = { Text("City") }, isError = state.cityError != null)
        if (state.cityError != null) Text(state.cityError, color = MaterialTheme.colorScheme.error)

        OutlinedTextField(value = state.zip, onValueChange = onZipChanged, label = { Text("ZIP") }, isError = state.zipError != null)
        if (state.zipError != null) Text(state.zipError, color = MaterialTheme.colorScheme.error)

        OutlinedTextField(value = state.country, onValueChange = onCountryChanged, label = { Text("Country") }, isError = state.countryError != null)
        if (state.countryError != null) Text(state.countryError, color = MaterialTheme.colorScheme.error)

        Spacer(modifier = Modifier.height(16.dp))

        Button(onClick = onSubmit, enabled = !state.isLoading) {
            if (state.isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            else Text("Submit")
        }

        if (state.saveErrorMessage != null) {
            Text(text = state.saveErrorMessage, color = MaterialTheme.colorScheme.error)
        }
    }
}
