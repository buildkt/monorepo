package com.buildkt.pricetrack.feature.supermarketform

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
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextField
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument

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
        title = if (state.isEditMode) "Edit supermarket" else "Add supermarket",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(SupermarketFormIntent.NavigateBack) },
        bottomBar = {
            Button(
                onClick = { onIntent(SupermarketFormIntent.SaveChanges) },
                enabled = state.isFormValid && !state.isLoading,
                text = if (state.isEditMode) "Save" else "Add",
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
                TextField(
                    value = state.name,
                    onValueChange = { onIntent(SupermarketFormIntent.NameChanged(it)) },
                    label = "Supermarket name",
                    errorText = state.nameError,
                )
                state.nameError?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

                TextField(
                    value = state.logoUri,
                    onValueChange = { onIntent(SupermarketFormIntent.LogoUriChanged(it)) },
                    label = "Logo URL",
                    supportingText = "Image URL for the supermarket logo (optional)",
                )

                TextField(
                    value = state.mapsLink,
                    onValueChange = { onIntent(SupermarketFormIntent.MapsLinkChanged(it)) },
                    label = "Google Maps link",
                    errorText = state.mapsLinkError,
                )
                state.mapsLinkError?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

                state.saveSupermarketError?.let { Text(text = it.message.orEmpty(), color = MaterialTheme.colorScheme.error) }
            }
        },
    )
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
