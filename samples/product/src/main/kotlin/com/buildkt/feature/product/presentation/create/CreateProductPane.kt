package com.buildkt.feature.product.presentation.create

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.SurfaceTopAppBar
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@MviScreen(
    uiState = CreateProductUiState::class,
    intent = CreateProductIntent::class
)
@Composable
fun CreateProductPane(
    state: CreateProductUiState,
    onIntent: (CreateProductIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    Scaffold(
        modifier = modifier,
        topBar = {
            SurfaceTopAppBar(
                title = "Create Product",
                onBackClicked = { onIntent(CreateProductIntent.BackClicked) },
            )
        },
        bottomBar = {
            Button(
                onClick = { onIntent(CreateProductIntent.SaveClicked) },
                text = "Save Product",
                isLoading = state.isSaving,
                enabled = state.canSubmit,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(MaterialTheme.spacers.medium),
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
    ) { paddingValues ->
        LazyColumn(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .padding(horizontal = MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium),
        ) {
            item {
                TextField(
                    value = state.name,
                    onValueChange = { onIntent(CreateProductIntent.NameChanged(it)) },
                    label = "Product Name",
                    errorText = state.nameError,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                TextField(
                    value = state.description,
                    onValueChange = { onIntent(CreateProductIntent.DescriptionChanged(it)) },
                    label = "Description",
                    errorText = state.descriptionError,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    singleLine = false,
                )
            }
            item {
                TextField(
                    value = state.price,
                    onValueChange = { onIntent(CreateProductIntent.PriceChanged(it)) },
                    label = "Price",
                    errorText = state.priceError,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Default State")
@Composable
private fun CreateProductPanePreview() {
    ExtendedMaterialTheme {
        CreateProductPane(
            state = CreateProductUiState(),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

@Preview(showBackground = true, name = "With Input")
@Composable
private fun CreateProductPaneWithInputPreview() {
    ExtendedMaterialTheme {
        CreateProductPane(
            state =
                CreateProductUiState(
                    name = "New Wireless Mouse",
                    description = "An ergonomic mouse with long battery life.",
                    price = "49.99",
                ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

@Preview(showBackground = true, name = "With Error")
@Composable
private fun CreateProductPaneWithErrorPreview() {
    ExtendedMaterialTheme {
        CreateProductPane(
            state =
                CreateProductUiState(
                    name = "",
                    description = "A valid description.",
                    price = "invalid-price",
                    nameError = "Product name cannot be empty.",
                    priceError = "Please enter a valid price.",
                ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

@Preview(showBackground = true, name = "Saving State")
@Composable
private fun CreateProductPaneSavingPreview() {
    ExtendedMaterialTheme {
        CreateProductPane(
            state =
                CreateProductUiState(
                    name = "New Wireless Mouse",
                    description = "An ergonomic mouse with long battery life.",
                    price = "49.99",
                    isSaving = true,
                ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
