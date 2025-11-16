package com.fabrik.feature.restaurants.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.fabrik.design.theme.BlueprintTheme
import com.fabrik.design.theme.spacers
import com.fabrik.mvi.NavigablePane
import kotlinx.coroutines.flow.flowOf

@Composable
@NavigablePane(reducer = RestaurantDetailReducer::class)
fun RestaurantDetailPane(
    restaurantId: String, // Injected by the KSP-generated code from the route
    state: RestaurantDetailUiState,
    onIntent: (RestaurantDetailIntent) -> Unit,
) {
    LaunchedEffect(restaurantId) {
        onIntent(RestaurantDetailIntent.LoadRestaurantInfo(restaurantId))
    }

    Scaffold(
        topBar = {
            DynamicTopAppBar(
                title = if (state.isLoading) "" else state.restaurantInfo.name,
                onBackClicked = { onIntent(RestaurantDetailIntent.BackClicked) },
                onSearchClicked = { onIntent(RestaurantDetailIntent.SearchClicked) }
            )
        }
    ) { paddingValues ->
        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            val menuItems = state.menuItems.collectAsLazyPagingItems()
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(bottom = MaterialTheme.spacers.large)
            ) {
                item {
                    RestaurantHeader(info = state.restaurantInfo)
                }

                // Handle loading/error for the list itself
                when (menuItems.loadState.refresh) {
                    is LoadState.Loading -> {
                        item {
                            Box(modifier = Modifier.fillParentMaxWidth().padding(MaterialTheme.spacers.large), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                    is LoadState.Error -> {
                        item { Text("Error loading menu.", modifier = Modifier.padding(MaterialTheme.spacers.medium)) }
                    }
                    else -> {
                        items(
                            count = menuItems.itemCount,
                            key = menuItems.itemKey { it.id }
                        ) { index ->
                            val item = menuItems[index]
                            if (item != null) {
                                MenuItemRow(
                                    item = item,
                                    onItemClicked = { onIntent(RestaurantDetailIntent.MenuItemClicked(item.id)) },
                                    onAddClicked = { onIntent(RestaurantDetailIntent.AddToCartClicked(item.id)) }
                                )
                                Divider(thickness = 1.dp, color = MaterialTheme.colorScheme.surfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RestaurantHeader(info: RestaurantHeaderInfo) {
    Column(modifier = Modifier.padding(MaterialTheme.spacers.medium)) {
        // Hero image would be more complex, this is a placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .background(MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.shapes.medium)
        )
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.large))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Star, contentDescription = "Rating", tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
            Text(info.rating, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
            Text(" (${info.reviewCount})", style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
        Text(info.deliveryInfo, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(MaterialTheme.spacers.extraSmall))
        Text(info.minOrderValue, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MenuItemRow(
    item: MenuItem,
    onItemClicked: () -> Unit,
    onAddClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onItemClicked)
            .padding(MaterialTheme.spacers.medium),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
            Text(item.description, style = MaterialTheme.typography.bodyMedium, maxLines = 2, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.price, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                item.originalPrice?.let {
                    Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
                    Text(it, style = MaterialTheme.typography.bodyMedium, textDecoration = TextDecoration.LineThrough, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (item.tags.isNotEmpty()) {
                Spacer(modifier = Modifier.height(MaterialTheme.spacers.medium))
                Row {
                    item.tags.forEach { tag ->
                        Tag(text = tag, isHighlight = tag.contains("OFF"))
                        Spacer(modifier = Modifier.width(MaterialTheme.spacers.small))
                    }
                }
            }
        }
        Spacer(modifier = Modifier.width(MaterialTheme.spacers.medium))
        Box(contentAlignment = Alignment.BottomCenter) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current).data(item.imageUrl).crossfade(true).build(),
                contentDescription = item.name,
                modifier = Modifier.size(100.dp).clip(MaterialTheme.shapes.medium),
                contentScale = ContentScale.Crop
            )
            FloatingActionButton(
                onClick = onAddClicked,
                shape = CircleShape,
                modifier = Modifier.size(36.dp).offset(y = 12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add to cart")
            }
        }
    }
}

@Composable
private fun Tag(text: String, isHighlight: Boolean) {
    val backgroundColor = if (isHighlight) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
    val textColor = if (isHighlight) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text = text,
        color = textColor,
        style = MaterialTheme.typography.labelSmall,
        modifier = Modifier
            .background(backgroundColor, MaterialTheme.shapes.small)
            .padding(horizontal = MaterialTheme.spacers.small, vertical = MaterialTheme.spacers.extraSmall)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicTopAppBar(title: String, onBackClicked: () -> Unit, onSearchClicked: () -> Unit) {
    TopAppBar(
        title = { Text(title, maxLines = 1) },
        navigationIcon = {
            IconButton(onClick = onBackClicked) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
        },
        actions = {
            IconButton(onClick = onSearchClicked) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun RestaurantDetailPanePreview() {
    BlueprintTheme {
        val fakeMenu = flowOf(PagingData.from(listOf(
            MenuItem("1", "Fried mandu veggies", "Delicious crispy Korean dumplings with a vegetable filling. 6 pieces.", "€4.96", "€6.20", "url", listOf("20% OFF"))
        )))
        RestaurantDetailPane(
            restaurantId = "123",
            state = RestaurantDetailUiState(
                isLoading = false,
                restaurantInfo = RestaurantHeaderInfo(name = "Gochu Gang | Korean Fried Chicken", rating = "3.3", reviewCount = "100+", deliveryInfo = "€0 Delivery Fee • Uber One • 1.9 km", minOrderValue = "Min. order value for this store is €19.95"),
                menuItems = fakeMenu
            ),
            onIntent = {}
        )
    }
}
