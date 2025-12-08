package com.buildkt.feature.product.presentation.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.buildkt.feature.product.domain.Product
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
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
    val topAppBarState = rememberTopAppBarState()
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)

    CollectUiEvents(uiEvents, snackbarHostState)

    LaunchedEffect(Unit) {
        onIntent(ProductDetailIntent.PaneLaunched(productId))
    }

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            LargeTopAppBar(
                title = { Text(state.product?.name ?: "") },
                navigationIcon = {
                    IconButton(onClick = { onIntent(ProductDetailIntent.BackClicked) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        floatingActionButton = {
            state.product?.let {
                FloatingActionButton(
                    onClick = { onIntent(ProductDetailIntent.EditClicked(it.id)) },
                ) {
                    Row(
                        verticalAlignment = CenterVertically,
                        modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
                        horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.small),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Product",
                        )
                        Text(text = "Edit")
                    }
                }
            }
        },
    ) { paddingValues ->
        when {
            state.isLoading -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(paddingValues),
                ) {
                    CircularProgressIndicator()
                }
            }
            state.product != null -> {
                ProductContent(
                    product = state.product,
                    modifier = Modifier.padding(paddingValues),
                    onDeleteClicked = { onIntent(ProductDetailIntent.DeleteClicked(productId)) },
                )
            }
            // Optional: Handle error state here, e.g., show an error message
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
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.medium),
    ) {
        item {
            AsyncImage(
                model = product.imageUrl,
                contentDescription = "Image for ${product.name}",
                contentScale = ContentScale.Crop,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(4 / 3f),
            )
        }

        item {
            Column(
                modifier = Modifier.padding(horizontal = MaterialTheme.spacers.medium),
            ) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
                Text(
                    text = "$${product.price}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.large))
                Text(
                    text = "About this product",
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.5,
                )
            }
        }

        item {
            ListItem(
                headlineContent = {
                    Button(
                        onClick = onDeleteClicked,
                        text = "Delete Product",
                        style = ButtonStyle.Text,
                        modifier = Modifier.fillMaxWidth(),
                    )
                },
            )
        }

        item {
            // Add some extra space at the bottom to ensure content is well above the FAB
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
