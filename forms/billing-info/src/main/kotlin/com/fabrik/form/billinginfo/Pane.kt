
package com.fabrik.form.billinginfo
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.fabrik.design.component.*

@Composable
fun BillingInfoPane(
    state: BillingInfoUiState,
    onIntent: (BillingInfoIntent) -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (state.error != null) {
        Snackbar { Text(state.error) }
    }

    if (state == BillingInfoUiState()) {
        onSaved()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DecoratedTextField(
            label = { TextFieldLabel("First Name") },
            textField = {
                OutlinedTextField(
                    value = state.firstName,
                    onValueChange = { onIntent(BillingInfoIntent.FirstNameChanged(it)) },
                    isError = state.firstNameError != null,
                    singleLine = true
                )
            },
            error = state.firstNameError?.let { { TextFieldError(it) } }
        )

        DecoratedTextField(
            label = { TextFieldLabel("Last Name") },
            textField = {
                OutlinedTextField(
                    value = state.lastName,
                    onValueChange = { onIntent(BillingInfoIntent.LastNameChanged(it)) },
                    isError = state.lastNameError != null,
                    singleLine = true
                )
            },
            error = state.lastNameError?.let { { TextFieldError(it) } }
        )

        DecoratedTextField(
            label = { TextFieldLabel("Address") },
            textField = {
                OutlinedTextField(
                    value = state.address,
                    onValueChange = { onIntent(BillingInfoIntent.AddressChanged(it)) },
                    isError = state.addressError != null,
                    singleLine = true
                )
            },
            error = state.addressError?.let { { TextFieldError(it) } }
        )

        DecoratedTextField(
            label = { TextFieldLabel("City") },
            textField = {
                OutlinedTextField(
                    value = state.city,
                    onValueChange = { onIntent(BillingInfoIntent.CityChanged(it)) },
                    isError = state.cityError != null,
                    singleLine = true
                )
            },
            error = state.cityError?.let { { TextFieldError(it) } }
        )

        DecoratedTextField(
            label = { TextFieldLabel("ZIP Code") },
            textField = {
                OutlinedTextField(
                    value = state.zip,
                    onValueChange = { onIntent(BillingInfoIntent.ZipChanged(it)) },
                    isError = state.zipError != null,
                    singleLine = true
                )
            },
            error = state.zipError?.let { { TextFieldError(it) } }
        )

        Button(
            onClick = { onIntent(BillingInfoIntent.Submit) },
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Save Billing Info")
            }
        }
    }
}