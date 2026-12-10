package com.buildkt.pricetrack.feature.productdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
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
import com.buildkt.material3.components.Card
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ErrorState
import com.buildkt.material3.components.FloatingActionButton
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.ModalBottomSheet
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.pricetrack.domain.AppError
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberAxisLabelComponent
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.cartesian.data.LineCartesianLayerModel
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer.LineFill
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer.LineStroke
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer.Point
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer.PointProvider
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.ShapeComponent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@MviScreen(
    uiState = ProductDetailUiState::class,
    intent = ProductDetailIntent::class,
)
@OptIn(ExperimentalMaterial3Api::class)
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
        title = state.productName,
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
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                ) {
                    if (state.imageUrl != null) {
                        item {
                            AsyncImage(
                                model = state.imageUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = MaterialTheme.spacers.medium)
                                    .size(size = 240.dp)
                                    .clip(shape = MaterialTheme.shapes.large),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    state.productHelperText?.let {
                        item {
                            Text(
                                text = it,
                                style = TextStyle.Body,
                                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                            )
                        }
                    }

                    if (state.chartSeries.isNotEmpty()) {
                        item {
                            Spacer(modifier.size(MaterialTheme.spacers.small))

                            Text(
                                text = stringResource(id = R.string.pricetrack_product_detail_price_history_label),
                                style = TextStyle.Title,
                                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                            )
                        }

                        item {
                            Card(
                                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                            ) {
                                PriceHistoryChart(
                                    chartMinTimestamp = state.chartMinTimestamp,
                                    chartSeries = state.chartSeries,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp)
                                        .padding(all = MaterialTheme.spacers.medium),
                                )
                            }
                        }
                    }

                    item {
                        Spacer(modifier.size(MaterialTheme.spacers.small))

                        Text(
                            text = stringResource(id = R.string.pricetrack_product_detail_prices_by_supermarket_label),
                            style = TextStyle.Title,
                            modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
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
                                secondLine = stringResource(
                                    R.string.pricetrack_product_detail_recorded_label,
                                    uiState.recordedLabel
                                ),
                                onClick = {
                                    onIntent(
                                        ProductDetailIntent.SelectSupermarket(
                                            uiState.supermarketName,
                                            uiState.supermarketLogoUri
                                        )
                                    )
                                },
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
                                trailingContent = {
                                    Text(
                                        text = uiState.priceAmountCents,
                                        style = TextStyle.Title
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    )

    if (state.selectedSupermarketName != null) {
        val supermarketRecordings = remember(state.selectedSupermarketName, state.allRecordings) {
            state.allRecordings.filter { it.supermarketName == state.selectedSupermarketName }
        }

        ModalBottomSheet(
            onDismissRequest = { onIntent(ProductDetailIntent.DismissSupermarketSheet) }
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = MaterialTheme.spacers.large)
            ) {
                item {
                    ListItem(
                        modifier = Modifier.fillMaxWidth(),
                        content = {
                            Text(
                                text = state.selectedSupermarketName,
                                style = TextStyle.Title,
                            )
                        },
                        leadingContent = {
                            if (!state.supermarketLogoUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = state.supermarketLogoUrl,
                                    contentDescription = state.supermarketLogoUrl,
                                    modifier = Modifier
                                        .size(size = MaterialTheme.spacers.extraLarge)
                                        .clip(shape = MaterialTheme.shapes.small),
                                    contentScale = ContentScale.Fit,
                                )
                            }
                        },
                    )
                }
                items(supermarketRecordings, key = { it.priceId }) { recording ->
                    ListItem(
                        modifier = Modifier.fillMaxWidth(),
                        firstLine = recording.recordedLabel,
                        trailingContent = {
                            Text(
                                text = recording.priceAmountCents,
                                style = TextStyle.Title
                            )
                        },
                        onClick = {
                            onIntent(ProductDetailIntent.DismissSupermarketSheet)
                            onIntent(ProductDetailIntent.EditPrice(priceId = recording.priceId))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PriceHistoryChart(
    chartMinTimestamp: Long,
    chartSeries: List<ChartSeriesUiState>,
    modifier: Modifier = Modifier,
) {
    // The model is built in composition rather than with a CartesianChartModelProducer, whose transactions run off
    // the main thread: that way the chart is drawn in the first frame, and screenshot tests capture it every time.
    val model = remember(chartSeries) {
        val plottable = chartSeries.filter { it.points.isNotEmpty() }
        if (plottable.isEmpty()) {
            null
        } else {
            CartesianChartModel(
                LineCartesianLayerModel.build {
                    plottable.forEach { series ->
                        series(
                            x = series.points.map { it.x },
                            y = series.points.map { it.price },
                        )
                    }
                },
            )
        }
    } ?: return

    val dateFormat = remember {
        SimpleDateFormat("dd MMM", Locale.getDefault())
    }

    val lineColors = listOf(
        MaterialTheme.colorScheme.primary,
        MaterialTheme.colorScheme.secondary,
        MaterialTheme.colorScheme.tertiary,
        MaterialTheme.colorScheme.error,
    )

    val lineProvider = remember(lineColors) {
        LineCartesianLayer.LineProvider.series(
            lineColors.map { color ->
                LineCartesianLayer.Line(
                    fill = LineFill.single(Fill(color)),
                    stroke = LineStroke.Continuous(
                        thickness = 2.dp,
                    ),
                    pointProvider = PointProvider.single(
                        point = Point(
                            size = 8.dp,
                            component = ShapeComponent(
                                fill = Fill(color),
                                shape = CircleShape
                            )
                        ),
                    ),
                )
            },
        )
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberLineCartesianLayer(lineProvider = lineProvider),

            startAxis = VerticalAxis.rememberStart(
                valueFormatter = CartesianValueFormatter { _, value, _ ->
                    "€%.2f".format(value)
                },
                label = rememberAxisLabelComponent(
                    style = androidx.compose.ui.text.TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                ),
                guideline = null,
            ),

            bottomAxis = HorizontalAxis.rememberBottom(
                valueFormatter = CartesianValueFormatter { _, value, _ ->
                    val timestamp = chartMinTimestamp + (value * MILLIS_PER_DAY).toLong()

                    dateFormat.format(Date(timestamp))
                },
                label = rememberAxisLabelComponent(
                    style = androidx.compose.ui.text.TextStyle(
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                ),
                guideline = null,
            ),
        ),

        model = model,
        modifier = modifier,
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

        else -> stringResource(R.string.pricetrack_product_detail_error_unknown)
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
                    allRecordings = listOf(
                        PriceWithSupermarketUiState(
                            priceAmountCents = "€3.00",
                            priceId = "p1",
                            supermarketLogoUri = "",
                            supermarketName = "Albert Heijn",
                            recordedLabel = "Aug 14, 2026",
                        ),
                        PriceWithSupermarketUiState(
                            priceAmountCents = "€2.80",
                            priceId = "p2",
                            supermarketLogoUri = "",
                            supermarketName = "Albert Heijn",
                            recordedLabel = "Aug 12, 2026",
                        ),
                    ),
                    chartMinTimestamp = 1723420800000L, // Aug 12, 2026
                    chartSeries = listOf(
                        ChartSeriesUiState(
                            supermarketId = "s1",
                            supermarketName = "Albert Heijn",
                            points = listOf(
                                ChartPricePointUiState(recordedAtMillis = 1723420800000L, x = 0f, price = 2.8f),
                                ChartPricePointUiState(recordedAtMillis = 1723593600000L, x = 2f, price = 3f)
                            ),
                        )
                    )
                ),
                onIntent = {},
                productId = "1",
            )
        }
    }
}
