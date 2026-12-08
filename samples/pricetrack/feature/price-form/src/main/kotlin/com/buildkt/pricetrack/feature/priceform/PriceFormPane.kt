package com.buildkt.pricetrack.feature.priceform

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Euro
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import coil3.compose.AsyncImage
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectSavedStateResults
import com.buildkt.pricetrack.domain.AppError

@OptIn(ExperimentalMaterial3Api::class)
@MviScreen(
    uiState = PriceFormUiState::class,
    intent = PriceFormIntent::class,
)
@Composable
fun PriceFormPane(
    state: PriceFormUiState,
    onIntent: (PriceFormIntent) -> Unit,
    savedStateHandle: SavedStateHandle,
    modifier: Modifier = Modifier,
    @NavArgument productId: String = "",
    @NavArgument priceId: String? = null,
) {
    CollectSavedStateResults<PriceFormSavedState>(savedStateHandle) { result ->
        onIntent(PriceFormIntent.HandleSavedState(result))
    }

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
                        tint = MaterialTheme.colorScheme.error,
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
                    .padding(horizontal = MaterialTheme.spacers.medium),
            )
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
            ) {
                state.recordedAtLabel?.let { label ->
                    Text(
                        text = stringResource(id = R.string.pricetrack_price_form_originally_recorded_label, label),
                        style = TextStyle.BodySubtle,
                        modifier = Modifier
                            .padding(horizontal = MaterialTheme.spacers.medium)
                            .padding(bottom = MaterialTheme.spacers.medium)
                    )
                }

                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextField(
                        modifier = Modifier.fillMaxWidth(),
                        value = state.selectedSupermarket?.name.orEmpty(),
                        onValueChange = { /* supermarket chosen from list screen */ },
                        label = stringResource(id = R.string.pricetrack_price_form_supermarket_field_label),
                        leadingIcon = {
                            when (state.selectedSupermarket?.logoUri) {
                                null -> Icon(
                                    imageVector = Icons.Default.ShoppingCart,
                                    contentDescription = null
                                )

                                else -> AsyncImage(
                                    model = state.selectedSupermarket.logoUri,
                                    contentDescription = null,
                                    modifier = Modifier.size(size = 24.dp),
                                    contentScale = ContentScale.Fit,
                                )
                            }
                        },
                        readOnly = true,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null
                            )
                        },
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(shape = MaterialTheme.shapes.large)
                            .clickable { onIntent(PriceFormIntent.SelectSupermarket) }
                    )
                }

                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.amountInput,
                    onValueChange = { onIntent(PriceFormIntent.AmountChanged(it)) },
                    errorText = when (state.amountError) {
                        AmountValidationErrorType.REQUIRED -> stringResource(
                            id = R.string.pricetrack_price_form_price_field_required_error
                        )
                        AmountValidationErrorType.INVALID_FORMAT -> stringResource(
                            id = R.string.pricetrack_price_form_price_field_invalid_format_error
                        )
                        null -> null
                    },
                    label = stringResource(id = R.string.pricetrack_price_form_price_field_label),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Euro,
                            contentDescription = null
                        )
                    },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                    ),
                )

                state.error?.let {
                    Text(text = it.asString(), color = MaterialTheme.colorScheme.error)
                }
            }
        },
    )
}

/**
 * Resolves [AppError] into a user-friendly string for the Price Form screen.
 */
@Composable
private fun AppError.asString(): String = when (this) {
    is AppError.Data.Network -> when (type) {
        AppError.Data.NetworkType.NO_INTERNET -> stringResource(R.string.pricetrack_price_form_error_no_internet)
        AppError.Data.NetworkType.SERVER_ERROR,
        AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(R.string.pricetrack_price_form_error_server)

        else -> message ?: stringResource(R.string.pricetrack_price_form_error_unknown)
    }

    is AppError.Data.Local -> stringResource(R.string.pricetrack_price_form_error_unknown)
    is AppError.Auth -> stringResource(R.string.pricetrack_price_form_error_unknown)
    is AppError.Unknown -> stringResource(R.string.pricetrack_price_form_error_unknown)
    is AppError.ValidationError -> stringResource(R.string.pricetrack_price_form_error_unknown)
}

@PreviewLightDark
@Composable
private fun PriceFormPanePreview() {
    ExtendedMaterialTheme {
        PriceFormPane(
            state = PriceFormUiState(
                isEditMode = true,
                supermarkets = listOf(SupermarketOption("1", "Albert Heijn")),
                selectedSupermarket = null,
                recordedAtLabel = "2023-01-01",
                amountInput = "3.00",
            ),
            onIntent = {},
            savedStateHandle = SavedStateHandle(),
            productId = "p1",
        )
    }
}
