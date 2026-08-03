package com.buildkt.pricetrack.feature.supermarketlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import coil3.compose.AsyncImage
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.pricetrack.domain.Supermarket

@MviScreen(
    uiState = SupermarketListUiState::class,
    intent = SupermarketListIntent::class,
)
@Composable
fun SupermarketListPane(
    state: SupermarketListUiState,
    onIntent: (SupermarketListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) { onIntent(SupermarketListIntent.PaneLaunched) }

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.price_track_supermarket_list_title),
        isLoading = state.isLoading,
        onBackClicked = { onIntent(SupermarketListIntent.BackClicked) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(SupermarketListIntent.AddSupermarketClicked) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(id = R.string.price_track_supermarket_list_add_action_content_desc)
                )
            }
        },
        content = {
            if (state.supermarkets.isEmpty() && !state.isLoading) {
                EmptyState(
                    title = stringResource(id = R.string.price_track_supermarket_list_empty_state_title),
                    description = stringResource(id = R.string.price_track_supermarket_list_empty_state_description)
                )
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(MaterialTheme.spacers.medium),
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                ) {
                    items(state.supermarkets, key = { it.id }) { supermarket ->
                        ListItem(
                            modifier = Modifier.fillMaxWidth(),
                            firstLine = supermarket.name,
                            secondLine = supermarket.mapsLink,
                            onClick = { onIntent(SupermarketListIntent.SupermarketClicked(supermarketId = supermarket.id)) },
                            leadingContent = {
                                if (supermarket.logoUri.isNotBlank()) {
                                    AsyncImage(
                                        model = supermarket.logoUri,
                                        contentDescription = supermarket.name,
                                        modifier = Modifier.size(size = MaterialTheme.spacers.extraLarge),
                                        contentScale = ContentScale.Fit,
                                    )
                                }
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        onIntent(
                                            SupermarketListIntent.DeleteSupermarketClicked(supermarketId = supermarket.id),
                                        )
                                    },
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete")
                                }
                            },
                        )
                    }
                }
            }
        },
    )
}

@PreviewLightDark
@Composable
private fun SupermarketListPanePreview() {
    ExtendedMaterialTheme {
        SupermarketListPane(
            state = SupermarketListUiState(
                supermarkets = listOf(
                    Supermarket(
                        id = "1",
                        name = "Albert Heijn",
                        logoUri = "",
                        mapsLink = "https://maps.google.com",
                    ),
                ),
            ),
            onIntent = {},
        )
    }
}
