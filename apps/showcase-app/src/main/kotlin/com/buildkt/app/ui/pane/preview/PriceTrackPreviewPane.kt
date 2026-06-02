package com.buildkt.app.ui.pane.preview

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.buildkt.pricetrack.feature.productlist.ProductListPane
import com.buildkt.pricetrack.feature.productlist.ProductListUiState
import com.buildkt.pricetrack.domain.Product
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun PriceTrackPreviewPane(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier,
) {
    FlowPreview(
        title = "PriceTrack",
        description = "Track grocery prices per supermarket offline. Products support Dutch and local names.",
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier,
    ) {
        ProductListPane(
            state = ProductListUiState(
                products = listOf(
                    Product(id = "1", nameDutch = "Campina melk", nameLocal = "Leche Campina"),
                ),
            ),
            onIntent = {},
            uiEvents = emptyFlow(),
        )
    }
}
