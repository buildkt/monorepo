package com.buildkt.electronics.feature.listing

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.buildkt.electronics.domain.ProductCategory
import com.buildkt.material3.components.BottomNavigationBar
import com.buildkt.material3.components.LoadingIndicator
import com.buildkt.material3.components.NavigationBarItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@MviScreen(
    uiState = ListingUiState::class,
    intent = ListingIntent::class,
)
fun ListingPane(
    state: ListingUiState,
    onIntent: (ListingIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(ListingIntent.PaneLaunched) }

    val snackbarHostState = remember { SnackbarHostState() }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "Electronics",
        onBackClicked = null,
        snackbarHostState = snackbarHostState,
        actions = {
            var showSortMenu by remember { mutableStateOf(false) }

            IconButton(onClick = { showSortMenu = true }) {
                Icon(Icons.Default.Sort, contentDescription = "Sort")
            }

            DropdownMenu(
                expanded = showSortMenu,
                onDismissRequest = { showSortMenu = false },
            ) {
                SortOption.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.displayName) },
                        onClick = {
                            onIntent(ListingIntent.SortOptionSelected(option))
                            showSortMenu = false
                        },
                        leadingIcon = if (state.sortOption == option) {
                            { Icon(Icons.Default.Sort, contentDescription = null) }
                        } else {
                            null
                        },
                    )
                }
            }
        },
        bottomBar = {
            BottomNavigationBar(
                navigationBarItem1 = {
                    NavigationBarItem(
                        onClick = { },
                        label = "Browse",
                        icon = Icons.Outlined.Home,
                        selected = true,
                    )
                },
                navigationBarItem2 = {
                    NavigationBarItem(
                        onClick = { onIntent(ListingIntent.CreatePublicationTabClicked) },
                        label = "Sell",
                        icon = Icons.Outlined.AddBox,
                        selected = false,
                    )
                },
                navigationBarItem3 = {
                    NavigationBarItem(
                        onClick = { onIntent(ListingIntent.ProfileTabClicked) },
                        label = "Profile",
                        icon = Icons.Outlined.AccountCircle,
                        selected = false,
                    )
                },
            )
        },
        content = {
            Column(modifier = Modifier.fillMaxSize()) {
                SearchBar(
                    query = state.searchQuery,
                    onQueryChange = { onIntent(ListingIntent.SearchQueryChanged(it)) },
                    onSearch = { },
                    active = state.isSearchActive,
                    onActiveChange = { active ->
                        if (active) {
                            onIntent(ListingIntent.SearchActivated)
                        } else {
                            onIntent(ListingIntent.SearchDeactivated)
                        }
                    },
                    placeholder = { Text("Search electronics...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        AnimatedVisibility(
                            visible = state.searchQuery.isNotEmpty(),
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            IconButton(onClick = { onIntent(ListingIntent.SearchQueryChanged("")) }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MaterialTheme.spacers.medium),
                ) { }

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

                CategoryFilterChips(
                    selectedCategory = state.selectedCategory,
                    onCategorySelected = { onIntent(ListingIntent.CategorySelected(it)) },
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.small))

                if (state.isLoading) {
                    LoadingIndicator()
                } else {
                    ProductGrid(
                        products = state.filteredProducts,
                        onProductClicked = { onIntent(ListingIntent.ProductClicked(it)) },
                        onFavoriteToggled = { onIntent(ListingIntent.FavoriteToggled(it)) },
                        onBuyClicked = { onIntent(ListingIntent.BuyClicked(it)) },
                    )
                }
            }
        },
    )
}

@Composable
private fun CategoryFilterChips(
    selectedCategory: ProductCategory?,
    onCategorySelected: (ProductCategory?) -> Unit,
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = MaterialTheme.spacers.medium),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
    ) {
        item {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { onCategorySelected(null) },
                label = { Text("All") },
            )
        }
        items(ProductCategory.entries) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                label = { Text(category.displayName) },
            )
        }
    }
}

@Composable
private fun ProductGrid(
    products: List<ProductUiModel>,
    onProductClicked: (String) -> Unit,
    onFavoriteToggled: (String) -> Unit,
    onBuyClicked: (String) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(MaterialTheme.spacers.medium),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
    ) {
        items(products, key = { it.id }) { product ->
            ProductCard(
                product = product,
                onProductClicked = { onProductClicked(product.id) },
                onFavoriteToggled = { onFavoriteToggled(product.id) },
                onBuyClicked = { onBuyClicked(product.id) },
            )
        }
    }
}

@Composable
private fun ProductCard(
    product: ProductUiModel,
    onProductClicked: () -> Unit,
    onFavoriteToggled: () -> Unit,
    onBuyClicked: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onProductClicked),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            Box {
                AsyncImage(
                    model = product.imageUrl,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(MaterialTheme.shapes.medium),
                    contentScale = ContentScale.Crop,
                )

                IconButton(
                    onClick = onFavoriteToggled,
                    modifier = Modifier.align(Alignment.TopEnd),
                ) {
                    Icon(
                        imageVector = if (product.isFavorite) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = if (product.isFavorite) "Remove from favorites" else "Add to favorites",
                        tint = if (product.isFavorite) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }

            Column(modifier = Modifier.padding(MaterialTheme.spacers.small)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = product.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(MaterialTheme.spacers.extraSmall))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = product.formattedPrice,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )

                    IconButton(
                        onClick = onBuyClicked,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ShoppingCart,
                            contentDescription = "Buy",
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
