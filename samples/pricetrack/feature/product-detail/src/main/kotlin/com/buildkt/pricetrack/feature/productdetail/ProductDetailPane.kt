package com.buildkt.pricetrack.feature.productdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import com.buildkt.pricetrack.domain.PriceWithSupermarket
import com.buildkt.pricetrack.domain.Product
import com.buildkt.pricetrack.domain.formatEuros
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.text.DateFormat
import java.util.Date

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
    val dateFormat = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT) }

    LaunchedEffect(productId) { onIntent(ProductDetailIntent.PaneLaunched(productId = productId)) }
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) {
            onIntent(ProductDetailIntent.BackClicked)
        }
    }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.price_track_product_detail_product_screen_title),
        isLoading = state.isLoading,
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
            ) {
                item {
                    Text(
                        text = state.product?.name.orEmpty(),
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }

                item {
                    Text(
                        text = "Prices by supermarket",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = MaterialTheme.spacers.small),
                    )
                }
                if (state.prices.isEmpty() && !state.isLoading) {
                    item {
                        Text(
                            text = "No prices recorded yet. Tap + to add a price at a supermarket.",
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                items(state.prices, key = { it.price.id }) { entry ->
                    PriceListItem(
                        entry = entry,
                        dateFormat = dateFormat,
                        onEdit = { onIntent(ProductDetailIntent.EditPriceClicked(entry.price.id)) },
                        onDelete = { onIntent(ProductDetailIntent.DeletePriceClicked(entry.price.id)) },
                    )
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

@Composable
private fun PriceListItem(
    entry: PriceWithSupermarket,
    dateFormat: DateFormat,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val recordedLabel = dateFormat.format(Date(entry.price.recordedAtMillis))
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        firstLine = entry.supermarket.name,
        secondLine = formatEuros(entry.price.amountCents),
        thirdLine = "Recorded: $recordedLabel",
        onClick = onEdit,
        leadingContent = {
            if (entry.supermarket.logoUri.isNotBlank()) {
                AsyncImage(
                    model = entry.supermarket.logoUri,
                    contentDescription = entry.supermarket.name,
                    modifier = Modifier.size(40.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit price")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Outlined.Delete, contentDescription = "Delete price")
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun ProductDetailPanePreview() {
    ExtendedMaterialTheme {
        ProductDetailPane(
            state = ProductDetailUiState(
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
