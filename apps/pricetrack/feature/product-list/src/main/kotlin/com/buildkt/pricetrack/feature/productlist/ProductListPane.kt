package com.buildkt.pricetrack.feature.productlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.bootstrap.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import com.buildkt.pricetrack.domain.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@MviScreen(
    uiState = ProductListUiState::class,
    intent = ProductListIntent::class,
)
@Composable
fun ProductListPane(
    state: ProductListUiState,
    onIntent: (ProductListIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { onIntent(ProductListIntent.PaneLaunched) }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "Products",
        isLoading = state.isLoading,
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = { onIntent(ProductListIntent.SupermarketsClicked) }) {
                Icon(Icons.Outlined.Store, contentDescription = "Supermarkets")
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(ProductListIntent.AddProductClicked) }) {
                Icon(Icons.Default.Add, contentDescription = "Add product")
            }
        },
        content = {
            if (state.products.isEmpty() && !state.isLoading) {
                Text(
                    text = "No products yet. Tap + to add one (e.g. Campina milk).",
                    modifier = Modifier.padding(MaterialTheme.spacers.medium),
                    style = MaterialTheme.typography.bodyLarge,
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(MaterialTheme.spacers.medium),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                ) {
                    items(state.products, key = { it.id }) { product ->
                        ListItem(
                            modifier = Modifier.fillMaxWidth(),
                            firstLine = product.displayLabel(),
                            secondLine = buildSupporting(product),
                            onClick = { onIntent(ProductListIntent.ProductClicked(product.id)) },
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        onIntent(ProductListIntent.DeleteProductClicked(product.id))
                                    },
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                                }
                            },
                        )
                    }
                }
            }
            state.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(MaterialTheme.spacers.medium),
                )
            }
        },
    )
}

private fun buildSupporting(product: Product): String? {
    val parts = mutableListOf<String>()
    product.nameLocal?.takeIf { it.isNotBlank() }?.let { parts += "Local: $it" }
    product.nameDutch?.takeIf { it.isNotBlank() }?.let { parts += "Dutch: $it" }
    return parts.takeIf { it.isNotEmpty() }?.joinToString(" · ")
}

@PreviewLightDark
@Composable
private fun ProductListPanePreview() {
    ExtendedMaterialTheme {
        ProductListPane(
            state = ProductListUiState(
                products = listOf(
                    Product(id = "1", nameDutch = "Campina melk", nameLocal = "Leche Campina"),
                ),
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
