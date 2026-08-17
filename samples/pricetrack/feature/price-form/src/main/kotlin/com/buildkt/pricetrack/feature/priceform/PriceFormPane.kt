package com.buildkt.pricetrack.feature.priceform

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
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.TextField
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument

@OptIn(ExperimentalMaterial3Api::class)
@MviScreen(
    uiState = PriceFormUiState::class,
    intent = PriceFormIntent::class,
)
@Composable
fun PriceFormPane(
    state: PriceFormUiState,
    onIntent: (PriceFormIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument productId: String = "",
    @NavArgument priceId: String? = null,
) {
    var dropdownExpanded by remember { mutableStateOf(false) }
    val selectedName = state.supermarkets
        .find { it.id == state.selectedSupermarketId }
        ?.name
        .orEmpty()

    LaunchedEffect(productId, priceId) {
        onIntent(PriceFormIntent.LoadPriceForm(productId = productId, priceId = priceId))
    }

    ScreenScaffold(
        modifier = modifier,
        title = if (state.isEditMode) {
            stringResource(id = R.string.pricetrack_price_form_edit_screen_title)
        } else {
            stringResource(id = R.string.pricetrack_price_form_add_screen_title)
        },
        isLoading = state.isLoading,
        onBackClicked = { onIntent(PriceFormIntent.NavigateBack) },
        actions = {
            if (state.isEditMode) {
                IconButton(onClick = { onIntent(PriceFormIntent.DeletePrice) }) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = stringResource(
                            id = R.string.pricetrack_price_form_delete_action_content_description
                        )
                    )
                }
            }
        },
        bottomBar = {
            Button(
                onClick = { onIntent(PriceFormIntent.SaveChanges) },
                enabled = state.isFormValid && !state.isLoading,
                text = if (state.isEditMode) {
                    stringResource(id = R.string.pricetrack_price_form_update_button_label)
                } else {
                    stringResource(id = R.string.pricetrack_price_form_save_button_label)
                },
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
                        text = stringResource(id = R.string.pricetrack_price_form_originally_recorded_label, label),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(id = R.string.pricetrack_price_form_update_warning_label),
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
                            .menuAnchor(type = ExposedDropdownMenuAnchorType.PrimaryEditable, enabled = true),
                        value = selectedName,
                        onValueChange = { /* supermarket chosen from dropdown */ },
                        label = stringResource(id = R.string.pricetrack_price_form_supermarket_field_label),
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
                                    onIntent(PriceFormIntent.SupermarketSelected(option.id))
                                },
                            )
                        }
                    }
                }
                state.supermarketError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }

                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.amountInput,
                    onValueChange = { onIntent(PriceFormIntent.AmountChanged(it)) },
                    label = stringResource(id = R.string.pricetrack_price_form_price_field_label),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                    ),
                    errorText = state.amountError,
                )
                state.amountError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }

                state.error?.let {
                    Text(text = it.message.orEmpty(), color = MaterialTheme.colorScheme.error)
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun PriceFormPanePreview() {
    ExtendedMaterialTheme {
        PriceFormPane(
            state = PriceFormUiState(
                supermarkets = listOf(SupermarketOption("1", "Albert Heijn")),
                selectedSupermarketId = "1",
                amountInput = "3.00",
            ),
            onIntent = {},
            productId = "p1",
        )
    }
}
