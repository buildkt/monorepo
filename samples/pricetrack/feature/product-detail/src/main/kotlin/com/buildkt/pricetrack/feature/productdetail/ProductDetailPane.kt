package com.buildkt.pricetrack.feature.productdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@MviScreen(
    uiState = ProductDetailUiState::class,
    intent = ProductDetailIntent::class,
)
@Composable
fun ProductDetailPane(
    state: ProductDetailUiState,
    onIntent: (ProductDetailIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
    @NavArgument productId: String = "",
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(productId) { onIntent(ProductDetailIntent.PaneLaunched(productId = productId)) }
//    LaunchedEffect(state.isDeleted) {
//        if (state.isDeleted) {
//            onIntent(ProductDetailIntent.BackClicked)
//        }
//    }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.price_track_product_detail_product_screen_title),
        isLoading = state is ProductDetailUiState.Loading,
        onBackClicked = { onIntent(ProductDetailIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = { onIntent(ProductDetailIntent.DeleteProductClicked) }) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(id = R.string.price_track_product_detail_content_desc_delete_product_action)
                )
            }
            IconButton(onClick = { onIntent(ProductDetailIntent.EditProductClicked) }) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(id = R.string.price_track_product_detail_content_desc_edit_product_action)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(ProductDetailIntent.AddPriceClicked) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription =  stringResource(id = R.string.price_track_product_detail_content_desc_add_price_action)
                )
            }
        },
        content = {
            when(val state = state) {
                is ProductDetailUiState.Failure -> {
                    ErrorState(
                        title = stringResource(id = R.string.price_track_product_detail_something_went_wrong),
                        description = state.error,
                        onRetryClick = { TODO()  },
                        icon = Icons.Outlined.ErrorOutline,
                    )
                }
                is ProductDetailUiState.Loading -> {
                    LoadingIndicator()
                }
                is ProductDetailUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(all = MaterialTheme.spacers.medium),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium),
                    ) {
                        item {
                            Text(
                                text = state.productName,
                                style = MaterialTheme.typography.headlineSmall,
                            )
                        }

                        item {
                            Text(
                                text = stringResource(id = R.string.price_track_product_detail_prices_by_supermarket),
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(bottom = MaterialTheme.spacers.small),
                            )
                        }
                        if (state.prices.isEmpty()) {
                            item {
                                EmptyState(
                                    title = stringResource(id = R.string.price_track_product_detail_no_prices),
                                    description = stringResource(id = R.string.price_track_product_detail_no_prices_desc)
                                )
                            }
                        } else {
                            items(state.prices, key = { it.priceId }) { uiState ->
                                PriceListItem(
                                    uiState = uiState,
                                    onEdit = { onIntent(ProductDetailIntent.EditPriceClicked(priceId = uiState.priceId)) },
                                )
                            }
                        }
                    }
                }
            }
        },
    )
}

@Composable
private fun PriceListItem(
    onEdit: () -> Unit,
    uiState: PriceWithSupermarketUiState,
    modifier: Modifier = Modifier,
) {
    ListItem(
        modifier = modifier.fillMaxWidth(),
        firstLine = uiState.supermarketName,
        secondLine = uiState.priceAmountCents,
        thirdLine = stringResource(R.string.price_track_product_detail_recorded, uiState.recordedLabel),
        onClick = onEdit,
        leadingContent = {
            if (uiState.supermarketLogoUri.isNotBlank()) {
                AsyncImage(
                    model = uiState.supermarketLogoUri,
                    contentDescription = uiState.supermarketName,
                    modifier = Modifier.size(size = MaterialTheme.spacers.extraLarge),
                    contentScale = ContentScale.Fit,
                )
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun ProductDetailPanePreview_Error() {
    ExtendedMaterialTheme {
        ProductDetailPane(
            state = ProductDetailUiState.Failure(error = "Cannot load the prices at the moment."),
            onIntent = {},
            uiEvents = emptyFlow(),
            productId = "1",
        )
    }
}

@PreviewLightDark
@Composable
private fun ProductDetailPanePreview_Loading() {
    ExtendedMaterialTheme {
        ProductDetailPane(
            state = ProductDetailUiState.Loading,
            onIntent = {},
            uiEvents = emptyFlow(),
            productId = "1",
        )
    }
}

@PreviewLightDark
@Composable
private fun ProductDetailPanePreview_Success() {
    ExtendedMaterialTheme {
        ProductDetailPane(
            state = ProductDetailUiState.Success(
                product = Product(id = "1", name = "Campina melk", helperText = "Leche Campina"),
                prices = listOf(
                    PriceWithSupermarket(
                        price = com.buildkt.pricetrack.domain.ProductPrice(
                            id = "p1",
                            productId = "1",
                            supermarketId = "s1",
                            amountCents = 300,
                            recordedAtMillis = System.currentTimeMillis(),
                        ),
                        supermarket = com.buildkt.pricetrack.domain.Supermarket(
                            id = "s1",
                            name = "Albert Heijn",
                            logoUri = "",
                            mapsLink = "https://maps.google.com",
                        ),
                    ),
                ),
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
            productId = "1",
        )
    }
}
