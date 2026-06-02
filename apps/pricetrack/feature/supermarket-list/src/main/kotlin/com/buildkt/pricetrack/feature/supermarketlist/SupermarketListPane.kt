package com.buildkt.pricetrack.feature.supermarketlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.bootstrap.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.android.CollectUiEvents
import com.buildkt.mvi.android.UiEvent
import com.buildkt.pricetrack.domain.Supermarket
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@MviScreen(
    uiState = SupermarketListUiState::class,
    intent = SupermarketListIntent::class,
)
@Composable
fun SupermarketListPane(
    state: SupermarketListUiState,
    onIntent: (SupermarketListIntent) -> Unit,
    uiEvents: Flow<UiEvent>,
    modifier: Modifier = Modifier,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) { onIntent(SupermarketListIntent.PaneLaunched) }
    CollectUiEvents(uiEvents, snackbarHostState)

    ScreenScaffold(
        modifier = modifier,
        title = "Supermarkets",
        isLoading = state.isLoading,
        onBackClicked = { onIntent(SupermarketListIntent.BackClicked) },
        snackbarHostState = snackbarHostState,
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(SupermarketListIntent.AddSupermarketClicked) }) {
                Icon(Icons.Default.Add, contentDescription = "Add supermarket")
            }
        },
        content = {
            if (state.supermarkets.isEmpty() && !state.isLoading) {
                Text(
                    text = "Add supermarkets with name, logo URL, and Google Maps link.",
                    modifier = Modifier.padding(MaterialTheme.spacers.medium),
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
                            onClick = { onIntent(SupermarketListIntent.SupermarketClicked(supermarket.id)) },
                            leadingContent = {
                                if (supermarket.logoUri.isNotBlank()) {
                                    AsyncImage(
                                        model = supermarket.logoUri,
                                        contentDescription = supermarket.name,
                                        modifier = Modifier.size(40.dp),
                                        contentScale = ContentScale.Fit,
                                    )
                                }
                            },
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        onIntent(
                                            SupermarketListIntent.DeleteSupermarketClicked(supermarket.id),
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
            uiEvents = emptyFlow(),
        )
    }
}
