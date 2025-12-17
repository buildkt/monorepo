package com.buildkt.feature.product.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.buildkt.feature.product.domain.Product
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.math.BigDecimal

@MviScreen(
    uiState = ProductDetailUiState::class,
    intent = ProductDetailIntent::class,
)
@Composable
fun ProductDetailPane(
    @NavArgument productId: Long,
    state: ProductDetailUiState,
    onIntent: (ProductDetailIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    LaunchedEffect(productId) {
        onIntent(ProductDetailIntent.PaneLaunched(productId))
    }

    ScreenScaffold(
        modifier = modifier,
        title = state.product?.name ?: "",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(ProductDetailIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        bottomBar = {
            state.product?.let {
                Button(
                    onClick = { onIntent(ProductDetailIntent.EditClicked(productId = it.id)) },
                    text = "Edit Product",
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(all = MaterialTheme.spacers.medium),
                )
            }
        },
    ) {
        state.product?.let { product ->
            ProductContent(
                product = product,
                onDeleteClicked = { onIntent(ProductDetailIntent.DeleteClicked(productId)) },
            )
        }
    }
}

@Composable
private fun ProductContent(
    product: Product,
    onDeleteClicked: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
    ) {
        item {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = "Image for ${product.name}",
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f),
            )
        }

        item {
            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(MaterialTheme.spacers.medium),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "$${product.price}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))
                Text(
                    text = "About this product",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }

        item {
            HorizontalDivider(modifier = Modifier.padding(vertical = MaterialTheme.spacers.small))
            ListItem(
                headlineContent = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Button(
                            onClick = onDeleteClicked,
                            text = "Delete Product",
                            style = ButtonStyle.Text,
                        )
                    }
                },
            )
            // Add some extra space at the bottom to ensure content is well above the bottom bar
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductDetailPanePreview() {
    val sampleProduct =
        Product(
            id = 1L,
            name = "Modern Wireless Headphones",
            description =
                """
                Experience crystal clear audio with these stylish over-ear headphones. Features active noise cancellation, a 
                20-hour battery life, and seamless bluetooth connectivity. Perfect for music lovers and professionals alike.
                """.trimIndent(),
            price = BigDecimal("199.99"),
            imageUrl = "https://picsum.photos/id/1082/800/600",
        )
    ExtendedMaterialTheme {
        ProductDetailPane(
            productId = 1L,
            state =
                ProductDetailUiState(
                    product = sampleProduct,
                    isLoading = false,
                ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProductDetailPaneLoadingPreview() {
    ExtendedMaterialTheme {
        ProductDetailPane(
            productId = 1L,
            state = ProductDetailUiState(isLoading = true),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
