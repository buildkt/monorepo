package com.buildkt.pricetrack.feature.productsearch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemContentType
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.SurfaceTopAppBarSearch
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf

private const val SEARCH_DEBOUNCE_MS = 300L

@MviScreen(
    uiState = ProductSearchUiState::class,
    intent = ProductSearchIntent::class,
)
@Composable
fun ProductSearchPane(
    state: ProductSearchUiState,
    onIntent: (ProductSearchIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagingItems = state.results.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        onIntent(ProductSearchIntent.LoadBrands)
    }

    LaunchedEffect(state.query, state.selectedBrand) {
        if (state.query.isBlank() && state.selectedBrand == null) {
            onIntent(ProductSearchIntent.ClearSearch)
            return@LaunchedEffect
        }
        delay(duration = SEARCH_DEBOUNCE_MS.milliseconds)
        onIntent(ProductSearchIntent.TriggerSearch)
    }

    ScreenScaffold(
        modifier = modifier,
        topbar = {
            SurfaceTopAppBarSearch(
                query = state.query,
                onQueryChange = { onIntent(ProductSearchIntent.UpdateQuery(it)) },
                placeholder = stringResource(id = R.string.pricetrack_product_search_hint),
                onBackClicked = { onIntent(ProductSearchIntent.NavigateBack) }
            )
        },
        isLoading = state.isLoading,
        content = {
            Column(modifier = Modifier.fillMaxSize()) {
                if (state.availableBrands.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = MaterialTheme.spacers.small),
                        contentPadding = PaddingValues(horizontal = MaterialTheme.spacers.medium),
                        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small)
                    ) {
                        items(state.availableBrands) { brand ->
                            FilterChip(
                                selected = state.selectedBrand == brand,
                                onClick = {
                                    val newBrand = if (state.selectedBrand == brand) null else brand
                                    onIntent(ProductSearchIntent.UpdateSelectedBrand(newBrand))
                                },
                                label = { Text(brand) }
                            )
                        }
                    }
                }

                if (pagingItems.itemCount == 0 &&
                    !state.isLoading &&
                    (state.query.isNotBlank() || state.selectedBrand != null)
                ) {
                    EmptyState(
                        title = stringResource(id = R.string.pricetrack_product_search_empty_state_title),
                        description = stringResource(id = R.string.pricetrack_product_search_empty_state_description),
                        icon = Icons.Default.Search
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(all = MaterialTheme.spacers.medium),
                        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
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
                                onClick = { onIntent(ProductSearchIntent.ProductSelected(productId = product.id)) },
                                leadingContent = product.imageUrl?.let {
                                    {
                                        AsyncImage(
                                            model = it,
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
                                                        id = R.string.pricetrack_product_search_price_since_label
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
            }
        }
    )
}

@PreviewLightDark
@Composable
private fun ProductSearchPanePreview() {
    ExtendedMaterialTheme {
        ProductSearchPane(
            state = ProductSearchUiState(
                query = "Milk",
                availableBrands = listOf("Campina", "Arla", "Alpro"),
                selectedBrand = "Campina",
                results = flowOf(
                    value = PagingData.from(
                        data = listOf(
                            ProductUiState(
                                id = "1",
                                name = "Campina melk",
                                helperText = "Leche Campina",
                                sincePrice = "$ 12.23"
                            )
                        )
                    )
                )
            ),
            onIntent = {}
        )
    }
}
