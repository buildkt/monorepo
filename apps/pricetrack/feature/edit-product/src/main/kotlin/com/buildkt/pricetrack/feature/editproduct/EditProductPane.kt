package com.buildkt.pricetrack.feature.editproduct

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
import com.buildkt.material3.components.TextField
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@MviScreen(
    uiState = EditProductUiState::class,
    intent = EditProductIntent::class,
)
@Composable
fun EditProductPane(
    state: EditProductUiState,
    onIntent: (EditProductIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
    @NavArgument productId: String? = null,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(productId) { onIntent(EditProductIntent.PaneLaunched(productId = productId)) }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = if (state.isEditMode) "Edit product" else "Add product",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(EditProductIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        bottomBar = {
            Button(
                onClick = { onIntent(EditProductIntent.SaveClicked) },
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
                    value = state.nameLocal,
                    onValueChange = { onIntent(EditProductIntent.NameLocalChanged(it)) },
                    label = "Local name (Spanish)",
                    supportingText = "Optional if Dutch name is set",
                    errorText = state.nameError,
                )
                TextField(
                    value = state.nameDutch,
                    onValueChange = { onIntent(EditProductIntent.NameDutchChanged(it)) },
                    label = "Dutch name",
                    supportingText = "Optional if local name is set",
                    errorText = state.nameError,
                )
                state.nameError?.let { error ->
                    com.buildkt.material3.components.Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                state.saveErrorMessage?.let { error ->
                    com.buildkt.material3.components.Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun EditProductPanePreview() {
    ExtendedMaterialTheme {
        EditProductPane(
            state = EditProductUiState(nameLocal = "Leche Campina"),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
