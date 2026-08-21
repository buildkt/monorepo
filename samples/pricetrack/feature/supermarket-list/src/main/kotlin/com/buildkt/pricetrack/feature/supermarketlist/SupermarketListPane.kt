package com.buildkt.pricetrack.feature.supermarketlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.pricetrack.domain.AppError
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
    LaunchedEffect(Unit) { onIntent(SupermarketListIntent.LoadSupermarketList) }

    ScreenScaffold(
        modifier = modifier,
        title = stringResource(id = R.string.pricetrack_supermarket_list_screen_title),
        isLoading = state.isLoading,
        onBackClicked = { onIntent(SupermarketListIntent.NavigateBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(SupermarketListIntent.AddSupermarketClicked) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(
                        id = R.string.pricetrack_supermarket_list_add_button_content_description
                    )
                )
            }
        },
        content = {
            when {
                state.loadError != null && state.supermarkets.isEmpty() -> {
                    EmptyState(
                        title = stringResource(id = R.string.pricetrack_supermarket_list_error_state_title),
                        description = state.loadError.asString(),
                        actionText = stringResource(
                            id = R.string.pricetrack_supermarket_list_error_state_retry_button_label
                        ),
                        onActionClick = { onIntent(SupermarketListIntent.LoadSupermarketList) }
                    )
                }

                state.supermarkets.isEmpty() && !state.isLoading -> {
                    EmptyState(
                        title = stringResource(id = R.string.pricetrack_supermarket_list_empty_state_title),
                        description = stringResource(id = R.string.pricetrack_supermarket_list_empty_state_description)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(MaterialTheme.spacers.medium),
                        verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacers.small),
                    ) {
                        items(state.supermarkets, key = { it.id }) { supermarket ->
                            ListItem(
                                showDivider = true,
                                onClick = {
                                    onIntent(SupermarketListIntent.SupermarketClicked(supermarketId = supermarket.id))
                                },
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
                                    IconButton(onClick = {
                                        onIntent(
                                            SupermarketListIntent.OpenSupermarketWebsite(
                                                supermarketUrl = supermarket.mapsLink
                                            )
                                        )
                                    }) {
                                        Icon(
                                            imageVector = Icons.Default.Language,
                                            contentDescription = "",
                                        )
                                    }
                                },
                                firstLine = supermarket.name,
                            )
                        }
                    }
                }
            }
        },
    )
}

/**
 * Resolves [AppError] into a user-friendly string for the Supermarket List screen.
 */
@Composable
private fun AppError.asString(): String {
    return when (this) {
        is AppError.Data.Network -> when (type) {
            AppError.Data.NetworkType.NO_INTERNET -> stringResource(
                R.string.pricetrack_supermarket_list_error_no_internet
            )
            AppError.Data.NetworkType.SERVER_ERROR,
            AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(
                R.string.pricetrack_supermarket_list_error_server
            )
            else -> message ?: stringResource(R.string.pricetrack_supermarket_list_error_unknown)
        }
        is AppError.Data.Local -> stringResource(R.string.pricetrack_supermarket_list_error_unknown)
        is AppError.Unknown -> stringResource(R.string.pricetrack_supermarket_list_error_unknown)
        is AppError.ValidationError -> stringResource(R.string.pricetrack_supermarket_list_error_unknown)
    }
}

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@Composable
private fun SupermarketListPanePreview() {
    ExtendedMaterialTheme {
        val asyncImagePreviewHandler = AsyncImagePreviewHandler { ColorImage(Color.Red.toArgb()) }

        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides asyncImagePreviewHandler) {
            SupermarketListPane(
                state = SupermarketListUiState(
                    supermarkets = listOf(
                        Supermarket(
                            id = "1",
                            name = "Albert Heijn",
                            logoUri = "",
                            mapsLink = "https://maps.google.com",
                        ),
                        Supermarket(
                            id = "2",
                            name = "Jumbo",
                            logoUri = "",
                            mapsLink = "https://maps.google.com",
                        ),
                    ),
                ),
                onIntent = {},
            )
        }
    }
}
