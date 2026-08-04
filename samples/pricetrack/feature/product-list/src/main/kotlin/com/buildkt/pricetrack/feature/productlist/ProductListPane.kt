package com.buildkt.pricetrack.feature.productlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.RemoveShoppingCart
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.SavedStateHandle
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectSavedStateResults

@MviScreen(
    uiState = ProductListUiState::class,
    intent = ProductListIntent::class,
)
@Composable
fun ProductListPane(
    state: ProductListUiState,
    onIntent: (ProductListIntent) -> Unit,
    savedStateHandle: SavedStateHandle,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(key1 = Unit) { onIntent(ProductListIntent.LoadProductList) }

    CollectSavedStateResults<ProductListSavedState>(savedStateHandle) { result ->
        onIntent(ProductListIntent.HandleSavedState(result))
    }

    LaunchProductSnackbar(
        snackbarHostState = snackbarHostState,
        productSnackbarUiState = state.deletedProductSnackbar,
        onDismiss = { onIntent(ProductListIntent.RestoreDeletedProductRejected) },
        onActionPerformed = { onIntent(ProductListIntent.RestoreDeletedProductAccepted(productId = it.productId)) }
    )

    LaunchProductSnackbar(
        snackbarHostState = snackbarHostState,
        productSnackbarUiState = state.errorOnRestoringDeletedProductSnackbar,
        onDismiss = { onIntent(ProductListIntent.RestoreDeletedProductRejected) },
        onActionPerformed = { onIntent(ProductListIntent.RestoreDeletedProductAccepted(productId = it.productId)) }
    )

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.price_track_product_list_title),
        isLoading = state.isLoading,
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = { onIntent(ProductListIntent.NavigateToSupermarketList) }) {
                Icon(
                    imageVector = Icons.Outlined.Store,
                    contentDescription = stringResource(id = R.string.price_track_product_list_content_desc_supermarkets)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(ProductListIntent.AddNewProduct) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(id = R.string.price_track_product_list_content_desc_add_product_action)
                )
            }
        },
        content = {
            if (state.products.isEmpty() && !state.isLoading)
                EmptyState(
                    title = stringResource(id = R.string.price_track_product_list_empty_product_list_title),
                    description = stringResource(id = R.string.price_track_product_list_empty_product_list_desc),
                    icon = Icons.Default.RemoveShoppingCart
                )
            else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(all = MaterialTheme.spacers.medium),
                    verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
                ) {
                    itemsIndexed(items = state.products, key = { _, product -> product.id }) { index, product ->
                        ListItem(
                            modifier = Modifier.fillMaxWidth(),
                            showDivider = index < state.products.lastIndex,
                            firstLine = product.name,
                            secondLine = product.helperText,
                            trailingContent = when (val sincePrice = product.sincePrice) {
                                null, "" -> null
                                else -> {
                                    {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = stringResource(id = R.string.price_track_product_list_price_since_label),
                                                style = TextStyle.BodySubtle
                                            )
                                            Text(
                                                text = sincePrice,
                                                style = TextStyle.Body
                                            )
                                        }
                                    }
                                }
                            },
                            onClick = { onIntent(ProductListIntent.ProductSelected(productId = product.id)) },
                        )
                    }
                }
            }
            state.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                )
            }
        },
    )
}

@Composable
private fun LaunchProductSnackbar(
    onDismiss: () -> Unit,
    onActionPerformed: (ProductSnackbarUiState) -> Unit,
    snackbarHostState: SnackbarHostState,
    productSnackbarUiState: ProductSnackbarUiState?,
) {
    LaunchedEffect(productSnackbarUiState) {
        if (productSnackbarUiState != null && productSnackbarUiState.snackbarUiState != null) {
            val result = snackbarHostState.showSnackbar(
                message = productSnackbarUiState.snackbarUiState.message,
                actionLabel = productSnackbarUiState.snackbarUiState.actionLabel
            )

            when (result) {
                SnackbarResult.Dismissed -> onDismiss()
                SnackbarResult.ActionPerformed -> onActionPerformed(productSnackbarUiState)
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ProductListPanePreview() {
    ExtendedMaterialTheme {
        ProductListPane(
            state = ProductListUiState(
                products = listOf(
                    ProductUiState(
                        id = "1", name = "Campina melk", helperText = "Leche Campina", sincePrice = "$ 12.23"
                    ),
                    ProductUiState(
                        id = "2", name = "Zoet appel", helperText = "Batata", sincePrice = "$ 14.00"
                    ),
                ),
            ),
            onIntent = {},
            savedStateHandle = SavedStateHandle(),
        )
    }
}

@PreviewLightDark
@Composable
private fun ProductListPanePreview_EmptyState() {
    ExtendedMaterialTheme {
        ProductListPane(
            state = ProductListUiState(
                products = emptyList(),
            ),
            onIntent = {},
            savedStateHandle = SavedStateHandle(),
        )
    }
}
