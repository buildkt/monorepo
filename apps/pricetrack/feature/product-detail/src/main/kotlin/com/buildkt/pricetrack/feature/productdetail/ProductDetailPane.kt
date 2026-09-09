package com.buildkt.pricetrack.feature.productdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.FloatingActionButton
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.pricetrack.domain.AppError

@MviScreen(
    uiState = ProductDetailUiState::class,
    intent = ProductDetailIntent::class,
)
@Composable
fun ProductDetailPane(
    state: ProductDetailUiState,
    onIntent: (ProductDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument productId: String = "",
) {
    val snackbarHostState = SnackbarHostState()
    LaunchedEffect(key1 = productId) { onIntent(ProductDetailIntent.LoadProduct(productId = productId)) }

    ScreenScaffold(
        modifier = modifier,
        isLoading = state.isLoading,
        onBackClicked = { onIntent(ProductDetailIntent.NavigateBack) },
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = { onIntent(ProductDetailIntent.DeleteProduct) }) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(
                        id = R.string.pricetrack_product_detail_delete_product_action_content_description
                    )
                )
            }
            IconButton(onClick = { onIntent(ProductDetailIntent.EditProduct) }) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = stringResource(
                        id = R.string.pricetrack_product_detail_edit_product_action_content_description
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(ProductDetailIntent.AddPrice) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(
                        id = R.string.pricetrack_product_detail_add_price_action_content_description
                    )
                )
            }
        },
        content = {
            if (state.error != null) {
                ErrorState(
                    title = stringResource(id = R.string.pricetrack_product_detail_error_state_title),
                    description = state.error.asString(),
                    onRetryClick = { onIntent(ProductDetailIntent.LoadProduct(productId = productId)) },
                    icon = Icons.Outlined.ErrorOutline,
                )
            } else if (state.isLoading && state.productId.isEmpty()) {
                LoadingIndicator()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(all = MaterialTheme.spacers.medium),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium),
                ) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small)) {
                            if (state.imageUrl != null) {
                                AsyncImage(
                                    model = state.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .size(size = 240.dp)
                                        .clip(shape = MaterialTheme.shapes.large),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Text(
                                text = state.productName,
                                style = TextStyle.Headline,
                            )
                            state.productHelperText?.let {
                                Text(
                                    text = it,
                                    style = TextStyle.BodySubtle
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = stringResource(id = R.string.pricetrack_product_detail_prices_by_supermarket_label),
                            style = TextStyle.Title,
                            modifier = Modifier.padding(bottom = MaterialTheme.spacers.small),
                        )
                    }
                    if (state.prices.isEmpty()) {
                        item {
                            EmptyState(
                                title = stringResource(
                                    id = R.string.pricetrack_product_detail_empty_state_no_prices_title
                                ),
                                description = stringResource(
                                    id = R.string.pricetrack_product_detail_empty_state_no_prices_description
                                )
                            )
                        }
                    } else {
                        items(state.prices, key = { it.priceId }) { uiState ->
                            ListItem(
                                modifier = modifier.fillMaxWidth(),
                                firstLine = uiState.supermarketName,
                                secondLine = uiState.priceAmountCents,
                                thirdLine = stringResource(
                                    R.string.pricetrack_product_detail_recorded_label,
                                    uiState.recordedLabel
                                ),
                                onClick = { onIntent(ProductDetailIntent.EditPrice(priceId = uiState.priceId)) },
                                leadingContent = {
                                    if (uiState.supermarketLogoUri.isNotBlank()) {
                                        AsyncImage(
                                            model = uiState.supermarketLogoUri,
                                            contentDescription = uiState.supermarketName,
                                            modifier = Modifier
                                                .size(size = MaterialTheme.spacers.extraLarge)
                                                .clip(shape = MaterialTheme.shapes.small),
                                            contentScale = ContentScale.Fit,
                                        )
                                    }
                                },
                            )
                        }
                    }
                }
            }
        },
    )
}

/**
 * Resolves [AppError] into a user-friendly string for the Product Detail screen.
 */
@Composable
private fun AppError.asString(): String = when (this) {
    is AppError.Data.Network -> when (type) {
        AppError.Data.NetworkType.NO_INTERNET -> stringResource(
            R.string.pricetrack_product_detail_error_no_internet
        )
        AppError.Data.NetworkType.SERVER_ERROR,
        AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(
            R.string.pricetrack_product_detail_error_server
        )
        else -> message ?: stringResource(R.string.pricetrack_product_detail_error_unknown)
    }
    is AppError.Data.Local -> stringResource(R.string.pricetrack_product_detail_error_unknown)
    is AppError.Auth -> stringResource(R.string.pricetrack_product_detail_error_unknown)
    is AppError.Unknown -> stringResource(R.string.pricetrack_product_detail_error_unknown)
    is AppError.ValidationError -> stringResource(R.string.pricetrack_product_detail_error_unknown)
}

@PreviewLightDark
@Composable
private fun ProductDetailPanePreview_Error() {
    ExtendedMaterialTheme {
        ProductDetailPane(
            state = ProductDetailUiState(
                error = AppError.Unknown(throwable = Throwable("Cannot load the prices at the moment.")),
            ),
            onIntent = {},
            productId = "1",
        )
    }
}

@PreviewLightDark
@Composable
private fun ProductDetailPanePreview_Loading() {
    ExtendedMaterialTheme {
        ProductDetailPane(
            state = ProductDetailUiState(isLoading = true),
            onIntent = {},
            productId = "1",
        )
    }
}

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@Composable
private fun ProductDetailPanePreview_Success() {
    ExtendedMaterialTheme {
        val previewHandler = AsyncImagePreviewHandler { ColorImage(color = Color.Gray.toArgb()) }

        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides previewHandler) {
            ProductDetailPane(
                state = ProductDetailUiState(
                    productId = "1",
                    productName = "Campina melk",
                    productHelperText = "Leche Campina",
                    imageUrl = "www.buildkt.com",
                    prices = listOf(
                        PriceWithSupermarketUiState(
                            priceAmountCents = "€3.00",
                            priceId = "p1",
                            supermarketLogoUri = "",
                            supermarketName = "Albert Heijn",
                            recordedLabel = "Aug 14, 2026",
                        ),
                    ),
                ),
                onIntent = {},
                productId = "1",
            )
        }
    }
}
