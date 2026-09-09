package com.buildkt.pricetrack.feature.supermarketdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Map
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import coil3.ColorImage
import coil3.annotation.ExperimentalCoilApi
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePreviewHandler
import coil3.compose.LocalAsyncImagePreviewHandler
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.material3.components.Button
import com.buildkt.material3.components.ButtonStyle
import com.buildkt.material3.components.EmptyState
import com.buildkt.material3.components.Icon
import com.buildkt.material3.components.IconButton
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.components.Text
import com.buildkt.material3.components.TextStyle
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen
import com.buildkt.mvi.NavArgument
import com.buildkt.pricetrack.domain.AppError
import com.buildkt.pricetrack.domain.Supermarket

@MviScreen(
    uiState = SupermarketDetailUiState::class,
    intent = SupermarketDetailIntent::class,
)
@Composable
fun SupermarketDetailPane(
    state: SupermarketDetailUiState,
    onIntent: (SupermarketDetailIntent) -> Unit,
    modifier: Modifier = Modifier,
    @NavArgument supermarketId: String = "",
) {
    LaunchedEffect(key1 = supermarketId) {
        onIntent(SupermarketDetailIntent.LoadSupermarket(supermarketId))
    }

    ScreenScaffold(
        modifier = modifier,
        isLoading = state.isLoading,
        onBackClicked = { onIntent(SupermarketDetailIntent.NavigateBack) },
        actions = {
            if (state.supermarket?.isCustom == true) {
                IconButton(onClick = { onIntent(SupermarketDetailIntent.DeleteSupermarket) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(
                            id = R.string.pricetrack_supermarket_detail_delete_button_content_description
                        )
                    )
                }
                IconButton(onClick = { onIntent(SupermarketDetailIntent.EditSupermarket) }) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(
                            id = R.string.pricetrack_supermarket_detail_edit_button_content_description
                        )
                    )
                }
            }
        },
        content = {
            when {
                state.loadError != null -> {
                    EmptyState(
                        title = stringResource(id = R.string.pricetrack_supermarket_detail_error_state_title),
                        description = state.loadError.asString(),
                        actionText = stringResource(
                            id = R.string.pricetrack_supermarket_detail_error_state_retry_button_label
                        ),
                        onActionClick = {
                            onIntent(SupermarketDetailIntent.LoadSupermarket(state.supermarketId))
                        }
                    )
                }

                state.supermarket != null -> {
                    val supermarket = state.supermarket
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(MaterialTheme.spacers.medium),
                        verticalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(space = MaterialTheme.spacers.medium)
                        ) {
                            if (supermarket.logoUri.isNotBlank()) {
                                AsyncImage(
                                    model = supermarket.logoUri,
                                    contentDescription = supermarket.name,
                                    modifier = Modifier
                                        .size(size = 64.dp)
                                        .clip(shape = MaterialTheme.shapes.medium),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            Text(
                                text = supermarket.name,
                                style = TextStyle.Display
                            )
                        }

                        if (supermarket.mapsLink.isNotBlank()) {
                            Button(
                                onClick = { onIntent(SupermarketDetailIntent.OpenMap) },
                                text = stringResource(id = R.string.pricetrack_supermarket_detail_open_map_button_label),
                                leadingIcon = Icons.Default.Map,
                                modifier = Modifier.fillMaxWidth(),
                                style = ButtonStyle.Outlined,
                            )
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun AppError.asString(): String {
    return when (this) {
        is AppError.Data.Network -> when (type) {
            AppError.Data.NetworkType.NO_INTERNET -> stringResource(
                R.string.pricetrack_supermarket_detail_error_no_internet
            )
            AppError.Data.NetworkType.SERVER_ERROR,
            AppError.Data.NetworkType.SERVICE_UNAVAILABLE -> stringResource(
                R.string.pricetrack_supermarket_detail_error_server
            )
            else -> message ?: stringResource(R.string.pricetrack_supermarket_detail_error_unknown)
        }
        is AppError.Data.Local -> stringResource(R.string.pricetrack_supermarket_detail_error_unknown)
        is AppError.Auth -> stringResource(R.string.pricetrack_supermarket_detail_error_unknown)
        is AppError.Unknown -> {
            if (throwable.message == "Supermarket not found.") {
                stringResource(R.string.pricetrack_supermarket_detail_error_not_found)
            } else {
                stringResource(R.string.pricetrack_supermarket_detail_error_unknown)
            }
        }
        is AppError.ValidationError -> stringResource(R.string.pricetrack_supermarket_detail_error_unknown)
    }
}

@OptIn(ExperimentalCoilApi::class)
@PreviewLightDark
@Composable
private fun SupermarketDetailPanePreview() {
    ExtendedMaterialTheme {
        val asyncImagePreviewHandler = AsyncImagePreviewHandler { ColorImage(Color.Red.toArgb()) }

        CompositionLocalProvider(LocalAsyncImagePreviewHandler provides asyncImagePreviewHandler) {
            SupermarketDetailPane(
                state = SupermarketDetailUiState(
                    supermarket = Supermarket(
                        id = "1",
                        name = "Albert Heijn",
                        logoUri = "https://logo.png",
                        mapsLink = "https://maps.google.com",
                    ),
                ),
                onIntent = {},
                supermarketId = "1",
            )
        }
    }
}
