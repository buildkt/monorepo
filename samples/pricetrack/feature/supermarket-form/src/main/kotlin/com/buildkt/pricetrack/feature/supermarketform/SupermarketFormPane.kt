package com.buildkt.pricetrack.feature.supermarketform

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.pricetrack.domain.AppError

@MviScreen(
    uiState = SupermarketFormUiState::class,
    intent = SupermarketFormIntent::class,
)
@Composable
fun SupermarketFormPane(
    state: SupermarketFormUiState,
    onIntent: (SupermarketFormIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument supermarketId: String? = null,
) {
    LaunchedEffect(supermarketId) {
        onIntent(SupermarketFormIntent.LoadSupermarket(supermarketId = supermarketId))
    }

    ScreenScaffold(
        modifier = modifier,
        title = if (state.isEditMode) {
            stringResource(id = R.string.pricetrack_supermarket_form_edit_screen_title)
        } else {
            stringResource(id = R.string.pricetrack_supermarket_form_add_screen_title)
        },
        isLoading = state.isLoading,
        onBackClicked = { onIntent(SupermarketFormIntent.NavigateBack) },
        bottomBar = {
            Button(
                onClick = { onIntent(SupermarketFormIntent.SaveChanges) },
                enabled = state.isFormValid && !state.isLoading,
                text = if (state.isEditMode) {
                    stringResource(id = R.string.pricetrack_supermarket_form_save_button_label)
                } else {
                    stringResource(id = R.string.pricetrack_supermarket_form_add_button_label)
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
                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.name,
                    onValueChange = { onIntent(SupermarketFormIntent.NameChanged(it)) },
                    label = stringResource(id = R.string.pricetrack_supermarket_form_name_field_label),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null
                        )
                    },
                    errorText = when (state.nameError) {
                        NameValidationErrorType.REQUIRED -> stringResource(
                            id = R.string.pricetrack_supermarket_form_name_field_required_error
                        )
                        null -> null
                    },
                )

                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.mapsLink,
                    onValueChange = { onIntent(SupermarketFormIntent.MapsLinkChanged(it)) },
                    label = stringResource(id = R.string.pricetrack_supermarket_form_maps_link_field_label),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = null
                        )
                    },
                    errorText = when (state.mapsLinkError) {
                        MapsLinkValidationErrorType.REQUIRED -> stringResource(
                            id = R.string.pricetrack_supermarket_form_maps_link_field_required_error
                        )
                        null -> null
                    },
                )

                TextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = state.logoUri,
                    onValueChange = { onIntent(SupermarketFormIntent.LogoUriChanged(it)) },
                    label = stringResource(id = R.string.pricetrack_supermarket_form_logo_url_field_label),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null
                        )
                    },
                    supportingText = stringResource(
                        id = R.string.pricetrack_supermarket_form_logo_url_field_supporting_text
                    ),
                )

                state.error?.let { Text(text = it.asString(), color = MaterialTheme.colorScheme.error) }
            }
        },
    )
}

/**
 * Resolves [AppError] into a user-friendly string for the Supermarket Form screen.
 */
@Composable
private fun AppError.asString(): String = when (this) {
    is AppError.Data.Network -> when (type) {
        AppError.Data.NetworkType.NO_INTERNET -> stringResource(
            R.string.pricetrack_supermarket_form_error_no_internet
        )
        AppError.Data.NetworkType.SERVER_ERROR,
        AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(
            R.string.pricetrack_supermarket_form_error_server
        )
        else -> message ?: stringResource(R.string.pricetrack_supermarket_form_error_unknown)
    }
    is AppError.Data.Local -> stringResource(R.string.pricetrack_supermarket_form_error_unknown)
    is AppError.Auth -> stringResource(R.string.pricetrack_supermarket_form_error_unknown)
    is AppError.Unknown -> stringResource(R.string.pricetrack_supermarket_form_error_unknown)
    is AppError.ValidationError -> stringResource(R.string.pricetrack_supermarket_form_error_unknown)
}

@PreviewLightDark
@Composable
private fun SupermarketFormPanePreview() {
    ExtendedMaterialTheme {
        SupermarketFormPane(
            state = SupermarketFormUiState(name = "Albert Heijn"),
            onIntent = {},
        )
    }
}
