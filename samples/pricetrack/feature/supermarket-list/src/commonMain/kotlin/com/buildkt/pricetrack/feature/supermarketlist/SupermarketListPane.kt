package com.buildkt.pricetrack.feature.supermarketlist

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.FloatingActionButton
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.ListItem
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket
import com.buildkt.pricetrack.feature.supermarketlist.resources.Res
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_add_button_content_description
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_custom_label
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_empty_state_description
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_empty_state_title
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_error_no_internet
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_error_server
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_error_state_retry_button_label
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_error_state_title
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_error_unknown
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_screen_title
import com.buildkt.pricetrack.feature.supermarketlist.resources.pricetrack_supermarket_list_selection_title
import org.jetbrains.compose.resources.stringResource

@MviScreen(
    uiState = SupermarketListUiState::class,
    intent = SupermarketListIntent::class,
)
@Composable
fun SupermarketListPane(
    state: SupermarketListUiState,
    onIntent: (SupermarketListIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument isSelectionMode: Boolean = false,
) {
    LaunchedEffect(isSelectionMode) { onIntent(SupermarketListIntent.LoadSupermarketList(isSelectionMode)) }

    ScreenScaffold(
        modifier = modifier,
        title = if (state.isSelectionMode) {
            stringResource(Res.string.pricetrack_supermarket_list_selection_title)
        } else {
            stringResource(Res.string.pricetrack_supermarket_list_screen_title)
        },
        isLoading = state.isLoading,
        onBackClicked = { onIntent(SupermarketListIntent.NavigateBack) },
        floatingActionButton = {
            FloatingActionButton(onClick = { onIntent(SupermarketListIntent.AddSupermarketClicked) }) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(
                        Res.string.pricetrack_supermarket_list_add_button_content_description
                    )
                )
            }
        },
        content = {
            when {
                state.loadError != null && state.supermarkets.isEmpty() -> {
                    EmptyState(
                        title = stringResource(Res.string.pricetrack_supermarket_list_error_state_title),
                        description = state.loadError.asString(),
                        actionText = stringResource(
                            Res.string.pricetrack_supermarket_list_error_state_retry_button_label
                        ),
                        onActionClick = { onIntent(SupermarketListIntent.LoadSupermarketList(state.isSelectionMode)) }
                    )
                }

                state.supermarkets.isEmpty() && !state.isLoading -> {
                    EmptyState(
                        title = stringResource(Res.string.pricetrack_supermarket_list_empty_state_title),
                        description = stringResource(Res.string.pricetrack_supermarket_list_empty_state_description)
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.supermarkets, key = { it.id }) { supermarket ->
                            ListItem(
                                onClick = {
                                    onIntent(SupermarketListIntent.SupermarketClicked(supermarketId = supermarket.id))
                                },
                                leadingContent = {
                                    if (supermarket.logoUri.isNotBlank()) {
                                        AsyncImage(
                                            model = supermarket.logoUri,
                                            contentDescription = supermarket.name,
                                            modifier = Modifier
                                                .size(size = 64.dp)
                                                .clip(shape = MaterialTheme.shapes.medium),
                                            contentScale = ContentScale.Fit,
                                        )
                                    }
                                },
                                firstLine = supermarket.name,
                                secondLine = if (supermarket.isCustom) {
                                    stringResource(Res.string.pricetrack_supermarket_list_custom_label)
                                } else {
                                    null
                                },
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
private fun AppError.asString(): String = when (this) {
    is AppError.Data.Network -> when (type) {
        AppError.Data.NetworkType.NO_INTERNET -> stringResource(
            Res.string.pricetrack_supermarket_list_error_no_internet
        )
        AppError.Data.NetworkType.SERVER_ERROR,
        AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(
            Res.string.pricetrack_supermarket_list_error_server
        )
        else -> stringResource(Res.string.pricetrack_supermarket_list_error_unknown)
    }
    is AppError.Data.Local -> stringResource(Res.string.pricetrack_supermarket_list_error_unknown)
    is AppError.Auth -> stringResource(Res.string.pricetrack_supermarket_list_error_unknown)
    is AppError.Unknown -> stringResource(Res.string.pricetrack_supermarket_list_error_unknown)
    is AppError.ValidationError -> stringResource(Res.string.pricetrack_supermarket_list_error_unknown)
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
