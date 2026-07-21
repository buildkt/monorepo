package com.buildkt.pricetrack.feature.editprice

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.TextField
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@OptIn(ExperimentalMaterial3Api::class)
@MviScreen(
    uiState = EditPriceUiState::class,
    intent = EditPriceIntent::class,
)
@Composable
fun EditPricePane(
    state: EditPriceUiState,
    onIntent: (EditPriceIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
    @NavArgument productId: String = "",
    @NavArgument priceId: String? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var dropdownExpanded by remember { mutableStateOf(false) }
    val selectedName = state.supermarkets
        .find { it.id == state.selectedSupermarketId }
        ?.name
        .orEmpty()

    LaunchedEffect(productId, priceId) {
        onIntent(EditPriceIntent.PaneLaunched(productId = productId, priceId = priceId))
    }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = if (state.isEditMode) "Edit price" else "Add price",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(EditPriceIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        actions = {
            if (state.isEditMode) {
                IconButton(onClick = { onIntent(EditPriceIntent.DeleteClicked) }) {
                    Icon(imageVector = Icons.Outlined.Delete, contentDescription = "Delete price")
                }
            }
        },
        bottomBar = {
            Button(
                onClick = { onIntent(EditPriceIntent.SaveClicked) },
                enabled = state.isFormValid && !state.isLoading,
                text = if (state.isEditMode) "Update price" else "Save price",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacers.medium),
            )
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(MaterialTheme.spacers.medium)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium),
            ) {
                state.recordedAtLabel?.let { label ->
                    Text(
                        text = "Originally recorded: $label",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Saving will update the price and set a new recorded time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = it },
                ) {
                    TextField(
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        value = selectedName,
                        onValueChange = { /* supermarket chosen from dropdown */ },
                        label = "Supermarket",
                        errorText = state.supermarketError,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                    ) {
                        state.supermarkets.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.name) },
                                onClick = {
                                    dropdownExpanded = false
                                    onIntent(EditPriceIntent.SupermarketSelected(option.id))
                                },
                            )
                        }
                    }
                }
                state.supermarketError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }

                TextField(
                    value = state.amountInput,
                    onValueChange = { onIntent(EditPriceIntent.AmountChanged(it)) },
                    label = "Price (€)",
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                    ),
                    errorText = state.amountError,
                )
                state.amountError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }

                state.saveErrorMessage?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun EditPricePanePreview() {
    ExtendedMaterialTheme {
        EditPricePane(
            state = EditPriceUiState(
                supermarkets = listOf(SupermarketOption("1", "Albert Heijn")),
                selectedSupermarketId = "1",
                amountInput = "3.00",
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
            productId = "p1",
        )
    }
}
