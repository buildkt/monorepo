package com.buildkt.feature.product.presentation.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.buildkt.feature.product.domain.Product
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.TextField
import com.buildkt.material3.components.TopAppBar
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.math.BigDecimal

@MviScreen(
    uiState = EditProductUiState::class,
    intent = EditProductIntent::class
)
@Composable
fun EditProductPane(
    @NavArgument productId: Long,
    state: EditProductUiState,
    onIntent: (EditProductIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(productId) {
        onIntent(EditProductIntent.PaneLaunched(productId))
    }

    CollectUiEvents(uiEvents, snackbarHostState)

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = "Edit Product",
                onBackClicked = { onIntent(EditProductIntent.BackClicked) },
            )
        },
        bottomBar = {
            Button(
                onClick = { onIntent(EditProductIntent.SaveClicked) },
                text = "Save Changes",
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
        if (state.isLoading) {
            Box(
                contentAlignment = Alignment.Center,
                modifier =
                    Modifier
                        .padding(paddingValues)
                        .fillMaxSize(),
            ) {
                CircularProgressIndicator()
            }
        } else {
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
                        onValueChange = { onIntent(EditProductIntent.NameChanged(it)) },
                        label = "Product Name",
                        errorText = state.nameError,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                item {
                    TextField(
                        value = state.description,
                        onValueChange = { onIntent(EditProductIntent.DescriptionChanged(it)) },
                        label = "Description",
                        errorText = state.descriptionError,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 4,
                        singleLine = false,
                    )
                }
                item {
                    TextField(
                        value = state.price,
                        onValueChange = { onIntent(EditProductIntent.PriceChanged(it)) },
                        label = "Price",
                        errorText = state.priceError,
                        enabled = !state.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Default State")
@Composable
private fun EditProductPanePreview() {
    val sampleProduct =
        Product(
            id = 1L,
            name = "Mechanical Keyboard",
            description = "A high-quality keyboard with satisfying tactile feedback.",
            price = BigDecimal("129.99"),
            imageUrl = "",
        )
    ExtendedMaterialTheme {
        EditProductPane(
            productId = 1L,
            state =
                EditProductUiState(
                    isLoading = false,
                    originalProduct = sampleProduct,
                    name = sampleProduct.name,
                    description = sampleProduct.description,
                    price = sampleProduct.price.toPlainString(),
                ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

@Preview(showBackground = true, name = "With Changes")
@Composable
private fun EditProductPaneWithChangesPreview() {
    val sampleProduct =
        Product(
            id = 1L,
            name = "Mechanical Keyboard",
            description = "A high-quality keyboard with satisfying tactile feedback.",
            price = BigDecimal("129.99"),
            imageUrl = "",
        )
    ExtendedMaterialTheme {
        EditProductPane(
            productId = 1L,
            state =
                EditProductUiState(
                    isLoading = false,
                    originalProduct = sampleProduct,
                    name = "Mechanical Keyboard (Gen 2)",
                    description = sampleProduct.description,
                    price = "149.99",
                ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

@Preview(showBackground = true, name = "Loading State")
@Composable
private fun EditProductPaneLoadingPreview() {
    ExtendedMaterialTheme {
        EditProductPane(
            productId = 1L,
            state = EditProductUiState(isLoading = true),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
