package com.buildkt.pricetrack.feature.productform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument

@MviScreen(
    uiState = ProductFormUiState::class,
    intent = ProductFormIntent::class,
)
@Composable
fun ProductFormPane(
    state: ProductFormUiState,
    onIntent: (ProductFormIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument productId: String? = null,
) {
    LaunchedEffect(key1 = productId) { onIntent(ProductFormIntent.LoadProduct(productId = productId)) }

    ScreenScaffold(
        modifier = modifier,
        title = if (state.isEditMode) {
            stringResource(id = R.string.pricetrack_product_form_edit_screen_title)
        } else {
            stringResource(id = R.string.pricetrack_product_form_add_screen_title)
        },
        isLoading = state.isLoading,
        onBackClicked = { onIntent(ProductFormIntent.NavigateBack) },
        bottomBar = {
            Button(
                onClick = { onIntent(ProductFormIntent.SaveChanges) },
                enabled = state.isFormValid && !state.isLoading,
                text = if (state.isEditMode) {
                    stringResource(id = R.string.pricetrack_product_form_save_button_label)
                } else {
                    stringResource(id = R.string.pricetrack_product_form_add_button_label)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacers.medium),
            )
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = MaterialTheme.spacers.medium)
                    .verticalScroll(state = rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium),
            ) {
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.name,
                    onValueChange = { onIntent(ProductFormIntent.NameChanged(value = it)) },
                    label = stringResource(id = R.string.pricetrack_product_form_name_field_label),
                    supportingText = stringResource(id = R.string.pricetrack_product_form_name_field_supporting_text),
                    errorText = state.nameError,
                )
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.helperText,
                    onValueChange = { onIntent(ProductFormIntent.HelperTextChanged(value = it)) },
                    label = stringResource(id = R.string.pricetrack_product_form_helper_text_field_label),
                    supportingText = stringResource(
                        id = R.string.pricetrack_product_form_helper_text_field_supporting_text
                    ),
                    errorText = state.nameError,
                )
                state.nameError?.let { error ->
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                if (state.isProductFound == false) {
                    Text(
                        text = stringResource(id = R.string.pricetrack_product_form_error_not_found),
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                if (state.error != null) {
                    Text(
                        text = stringResource(
                            R.string.pricetrack_product_form_error_generic,
                            state.error.message.orEmpty()
                        ),
                        color = MaterialTheme.colorScheme.error,
                    )
                } else if (state.isProductSaved == false) {
                    Text(
                        text = stringResource(id = R.string.pricetrack_product_form_error_cannot_save),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun ProductFormPanePreview(
    @PreviewParameter(ProductFormUiStateProvider::class) state: ProductFormUiState,
) {
    ExtendedMaterialTheme { ProductFormPane(state = state, onIntent = {}) }
}

private class ProductFormUiStateProvider : PreviewParameterProvider<ProductFormUiState> {
    override val values: Sequence<ProductFormUiState> = sequenceOf(
        ProductFormUiState(
            isEditMode = false,
        ),
        ProductFormUiState(
            name = "Appel",
            helperText = "Apple",
            isEditMode = false,
        ),
        ProductFormUiState(
            name = "Appel",
            helperText = "Apple",
            nameError = "This product already exists",
            isEditMode = false,
        ),
        ProductFormUiState(
            isEditMode = true,
            name = "Appel",
            helperText = "Apple",
        ),
        ProductFormUiState(
            isLoading = true,
        ),
    )
}
