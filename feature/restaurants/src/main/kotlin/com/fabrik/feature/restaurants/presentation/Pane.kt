package com.fabrik.feature.restaurants.presentation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.fabrik.material3.components.DynamicTopAppBar
import com.fabrik.material3.ExtendedMaterialTheme
import com.fabrik.material3.tokens.spacers
import com.fabrik.feature.restaurants.domain.RestaurantInfo
import com.fabrik.feature.restaurants.presentation.RestaurantsIntent.RestaurantSelected
import com.fabrik.material3.components.Button
import com.fabrik.mvi.NavigablePane
import kotlinx.coroutines.flow.flowOf

@Composable
@NavigablePane(reducer = RestaurantsReducer::class)
fun RestaurantsPane(
    state: RestaurantsUiState,
    onIntent: (RestaurantsIntent) -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(true) { onIntent(RestaurantsIntent.PaneLaunched) }

    val restaurantItems = state.restaurants.collectAsLazyPagingItems()

    Scaffold(
        modifier = modifier,
        topBar = { DynamicTopAppBar(title = "Restaurants") }
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = contentPadding),
            contentPadding = PaddingValues(all = MaterialTheme.spacers.medium),
            verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
        ) {
            items(
                count = restaurantItems.itemCount,
                key = restaurantItems.itemKey { it.id }
            ) { index ->
                val restaurant = restaurantItems[index]
                if (restaurant != null) {
                    RestaurantCard(
                        restaurant = restaurant,
                        onClick = { onIntent(RestaurantSelected(restaurantId = restaurant.id)) }
                    )
                }
            }

            item {
                when (restaurantItems.loadState.append) {
                    is LoadState.Loading -> LoadingIndicator(modifier = Modifier.fillMaxWidth())
                    is LoadState.Error -> ErrorItem(message = "Could not load more.", onRetry = { restaurantItems.retry() }, modifier = Modifier.fillMaxWidth())
                    else -> {}
                }
            }
        }

        when (restaurantItems.loadState.refresh) {
            is LoadState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is LoadState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues = contentPadding), contentAlignment = Alignment.Center) {
                    ErrorItem(message = "Could not load restaurants.", onRetry = { restaurantItems.retry() })
                }
            }
            else -> {}
        }
    }
}

@Composable
private fun RestaurantCard(restaurant: RestaurantInfo, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(modifier = modifier.clickable(onClick = onClick)) {
        Column {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(restaurant.imageUrl).crossfade(true).build(),
                contentDescription = "${restaurant.name} image",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = 140.dp)
                    .clip(shape = MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.padding(all = MaterialTheme.spacers.medium)) {

                Text(text = restaurant.name, style = MaterialTheme.typography.titleMedium)

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = restaurant.deliveryFee, style = MaterialTheme.typography.bodyMedium)
                    Text(text = " • ", style = MaterialTheme.typography.bodyMedium)

                    Icon(imageVector = Icons.Default.Star, contentDescription = "Rating", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text(text = restaurant.rating, style = MaterialTheme.typography.bodyMedium)
                    Text(text = " • ", style = MaterialTheme.typography.bodyMedium)

                    Text(text = restaurant.deliveryTime, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
private fun LoadingIndicator(modifier: Modifier = Modifier) {
    Box(modifier = modifier.padding(all = MaterialTheme.spacers.medium)) {
        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
    }
}

@Composable
private fun ErrorItem(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(all = MaterialTheme.spacers.medium),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(height = MaterialTheme.spacers.small))
        Button(onClick = onRetry, text = "Retry")
    }
}

@PreviewLightDark
@Composable
private fun RestaurantsPanePreview() {
    ExtendedMaterialTheme {
        val fakeRestaurants = flowOf(
            PagingData.from(
                listOf(
                    RestaurantInfo("1", "Subway", "url", "€0.99 Delivery Fee", "4.4 (490+)", "10 min"),
                    RestaurantInfo("2", "Bubble House", "url", "€1.49 Delivery Fee", "4.0 (10)", "18 min")
                )
            )
        )
        RestaurantsPane(state = RestaurantsUiState(restaurants = fakeRestaurants), onIntent = {})
    }
}
