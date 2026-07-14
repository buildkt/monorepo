package com.buildkt.pricetrack.feature.editsupermarket

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@MviScreen(
    uiState = EditSupermarketUiState::class,
    intent = EditSupermarketIntent::class,
)
@Composable
fun EditSupermarketPane(
    state: EditSupermarketUiState,
    onIntent: (EditSupermarketIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
    @NavArgument supermarketId: String? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(supermarketId) {
        onIntent(EditSupermarketIntent.PaneLaunched(supermarketId = supermarketId))
    }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = if (state.isEditMode) "Edit supermarket" else "Add supermarket",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(EditSupermarketIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        bottomBar = {
            Button(
                onClick = { onIntent(EditSupermarketIntent.SaveClicked) },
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
                    onValueChange = { onIntent(EditSupermarketIntent.NameChanged(it)) },
                    label = "Supermarket name",
                    errorText = state.nameError,
                )
                state.nameError?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

                TextField(
                    value = state.logoUri,
                    onValueChange = { onIntent(EditSupermarketIntent.LogoUriChanged(it)) },
                    label = "Logo URL",
                    supportingText = "Image URL for the supermarket logo (optional)",
                )

                TextField(
                    value = state.mapsLink,
                    onValueChange = { onIntent(EditSupermarketIntent.MapsLinkChanged(it)) },
                    label = "Google Maps link",
                    errorText = state.mapsLinkError,
                )
                state.mapsLinkError?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

                state.saveErrorMessage?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun EditSupermarketPanePreview() {
    ExtendedMaterialTheme {
        EditSupermarketPane(
            state = EditSupermarketUiState(name = "Albert Heijn"),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
