package com.buildkt.pricetrack.feature.productlist

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RemoveShoppingCart
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.SavedStateHandle
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.FloatingActionButton
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectSavedStateResults
import com.buildkt.pricetrack.domain.AppError
import kotlinx.coroutines.flow.flowOf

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
    val pagingItems = state.products.collectAsLazyPagingItems()

    val isRefreshing = pagingItems.loadState.refresh is LoadState.Loading
    val isLoading = state.isLoading || (isRefreshing && pagingItems.itemCount == 0)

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
        title = stringResource(id = R.string.pricetrack_product_list_screen_title),
        isLoading = isLoading,
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = { onIntent(ProductListIntent.NavigateToSearch) }) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(
                        id = R.string.pricetrack_product_list_search_action_content_description
                    )
                )
            }
            IconButton(onClick = { onIntent(ProductListIntent.NavigateToSupermarketList) }) {
                Icon(
                    imageVector = Icons.Outlined.Store,
                    contentDescription = stringResource(
                        id = R.string.pricetrack_product_list_supermarkets_content_description
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(ProductListIntent.AddNewProduct) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(
                        id = R.string.pricetrack_product_list_add_product_action_content_description
                    )
                )
            }
        },
        content = {
            if (pagingItems.itemCount == 0 && !state.isLoading) {
                EmptyState(
                    title = stringResource(id = R.string.pricetrack_product_list_empty_state_title),
                    description = stringResource(id = R.string.pricetrack_product_list_empty_state_description),
                    icon = Icons.Default.RemoveShoppingCart
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        count = pagingItems.itemCount,
                        key = pagingItems.itemKey { product: ProductUiState -> product.id },
                        contentType = pagingItems.itemContentType { "product" }
                    ) { index ->
                        val product = pagingItems[index] ?: return@items

                        ListItem(
                            modifier = Modifier.fillMaxWidth(),
                            firstLine = product.name,
                            secondLine = product.helperText,
                            onClick = { onIntent(ProductListIntent.ProductSelected(productId = product.id)) },
                            leadingContent = {
                                if (product.imageUrl == null) {
                                    Box(
                                        modifier = Modifier
                                            .size(size = 64.dp)
                                            .clip(MaterialTheme.shapes.medium)
                                            .background(MaterialTheme.colorScheme.surfaceVariant),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = null,
                                            modifier = Modifier.size(MaterialTheme.spacers.extraLarge),
                                        )
                                    }
                                } else {
                                    AsyncImage(
                                        model = product.imageUrl,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(size = 64.dp)
                                            .clip(shape = MaterialTheme.shapes.medium),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                            },
                            trailingContent = when (val sincePrice = product.sincePrice) {
                                null, "" -> null
                                else -> {
                                    {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = stringResource(
                                                    id = R.string.pricetrack_product_list_price_since_label
                                                ),
                                                style = TextStyle.Label
                                            )
                                            Text(
                                                text = sincePrice,
                                                style = TextStyle.Title,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            },
                        )
                    }
                }
            }
            state.error?.let { error ->
                Text(
                    text = error.asString(),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(all = MaterialTheme.spacers.medium),
                )
            }
        },
    )
}

/**
 * Resolves [AppError] into a user-friendly string for the Product List screen.
 */
@Composable
private fun AppError.asString(): String = when (this) {
    is AppError.Data.Network -> when (type) {
        AppError.Data.NetworkType.NO_INTERNET -> stringResource(R.string.pricetrack_product_list_error_no_internet)
        AppError.Data.NetworkType.SERVER_ERROR,
        AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(
            R.string.pricetrack_product_list_error_server
        )
        else -> message ?: stringResource(R.string.pricetrack_product_list_error_unknown)
    }
    is AppError.Data.Local -> stringResource(R.string.pricetrack_product_list_error_unknown)
    is AppError.Auth -> stringResource(R.string.pricetrack_product_list_error_unknown)
    is AppError.Unknown -> stringResource(R.string.pricetrack_product_list_error_unknown)
    is AppError.ValidationError -> stringResource(R.string.pricetrack_product_list_error_unknown)
}

@Composable
private fun LaunchProductSnackbar(
    onDismiss: () -> Unit,
    onActionPerformed: (ProductSnackbarUiState) -> Unit,
    snackbarHostState: SnackbarHostState,
    productSnackbarUiState: ProductSnackbarUiState?,
) {
    // Resolve the texts here: stringResource can't be called inside LaunchedEffect.
    val snackbarUiState = productSnackbarUiState?.snackbarUiState
    val message = snackbarUiState?.let { stringResource(id = it.messageRes) }
    val actionLabel = snackbarUiState?.actionLabelRes?.let { stringResource(id = it) }

    LaunchedEffect(productSnackbarUiState) {
        if (message != null) {
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel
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
                products = flowOf(
                    value = PagingData.from(
                        data = listOf(
                            ProductUiState(
                                id = "1",
                                name = "Campina melk",
                                helperText = "Leche Campina",
                                sincePrice = "$ 12.23"
                            ),
                            ProductUiState(
                                id = "2",
                                name = "Zoet appel",
                                helperText = "Batata",
                                sincePrice = "$ 14.00"
                            ),
                        )
                    )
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
                products = flowOf(value = PagingData.from(data = emptyList())),
            ),
            onIntent = {},
            savedStateHandle = SavedStateHandle(),
        )
    }
}
