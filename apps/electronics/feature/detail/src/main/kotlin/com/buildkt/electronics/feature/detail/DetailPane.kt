package com.buildkt.electronics.feature.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.AssistChip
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow

@Composable
@MviScreen(
    uiState = DetailUiState::class,
    intent = DetailIntent::class,
)
fun DetailPane(
    @NavArgument productId: String,
    state: DetailUiState,
    onIntent: (DetailIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(productId) { onIntent(DetailIntent.PaneLaunched(productId)) }

    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = state.product?.name ?: "Product Details",
        onBackClicked = { onIntent(DetailIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        actions = {
            IconButton(onClick = { onIntent(DetailIntent.FavoriteToggled) }) {
                Icon(
                    imageVector = if (state.product?.isFavorite == true) {
                        Icons.Filled.Favorite
                    } else {
                        Icons.Outlined.FavoriteBorder
                    },
                    contentDescription = "Favorite",
                    tint = if (state.product?.isFavorite == true) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
        },
        content = {
            if (state.isLoading) {
                LoadingIndicator()
            } else if (state.product != null) {
                DetailContent(
                    product = state.product,
                    onBuyClicked = { onIntent(DetailIntent.BuyClicked) },
                    onContactSellerClicked = { onIntent(DetailIntent.ContactSellerClicked) },
                )
            } else if (state.error != null) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = state.error,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        },
    )
}

@Composable
private fun DetailContent(
    product: ProductDetailUiModel,
    onBuyClicked: () -> Unit,
    onContactSellerClicked: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .clip(MaterialTheme.shapes.medium),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier.padding(MaterialTheme.spacers.medium),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = product.formattedPrice,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                )

                AssistChip(
                    onClick = { },
                    label = { Text(product.categoryDisplayName) },
                )
            }

            Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

            Text(
                text = product.name,
                style = MaterialTheme.typography.titleLarge,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

            Text(
                text = "Sold by ${product.sellerName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))

            Text(
                text = "Description",
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacers.extraSmall))

            Text(
                text = product.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(MaterialTheme.spacers.large))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
            ) {
                Button(
                    onClick = onBuyClicked,
                    modifier = Modifier.weight(1f),
                    text = "Buy Now",
                    leadingIcon = Icons.Outlined.ShoppingCart,
                )

                Button(
                    onClick = onContactSellerClicked,
                    modifier = Modifier.weight(1f),
                    text = "Contact",
                    leadingIcon = Icons.Outlined.Chat,
                )
            }
        }
    }
}
