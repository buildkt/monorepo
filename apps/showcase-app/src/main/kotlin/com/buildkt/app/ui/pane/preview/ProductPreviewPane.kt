package com.buildkt.app.ui.pane.preview

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.paging.PagingData
import com.buildkt.app.R
import com.buildkt.feature.product.domain.Product
import com.buildkt.feature.product.presentation.detail.ProductDetailPane
import com.buildkt.feature.product.presentation.detail.ProductDetailUiState
import com.buildkt.feature.product.presentation.edit.EditProductPane
import com.buildkt.feature.product.presentation.edit.EditProductUiState
import com.buildkt.feature.product.presentation.list.ProductListPane
import com.buildkt.feature.product.presentation.list.ProductListUiState
import com.buildkt.material3.ExtendedMaterialTheme
import java.math.BigDecimal
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

@Composable
fun ProductPreviewPane(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    FlowPreview(
        title = stringResource(R.string.product_preview_title),
        description = stringResource(R.string.product_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier
    ) {
        ExtendedMaterialTheme(colorScheme) {
            var contentIndex by remember { mutableIntStateOf(value = 1) }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(2000L) // Duration to show each composable
                    contentIndex = contentIndex % 3 + 1
                }
            }

            AnimatedContent(
                targetState = contentIndex,
                transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 600)) togetherWith
                        fadeOut(animationSpec = tween(durationMillis = 800))
                },
            ) { index ->
                when (index) {
                    1 -> ProductListPane(
                        state = ProductListUiState(
                            products = flowOf(
                                PagingData.from(
                                    listOf(
                                        Product(
                                            id = Long.MIN_VALUE,
                                            name = "Mechanical Keyboard",
                                            description = "A high-quality keyboard with satisfying tactile feedback.",
                                            price = BigDecimal("129.99"),
                                            imageUrl = "https://picsum.photos/id/1080/800/600",
                                        ),
                                        Product(
                                            id = Long.MAX_VALUE,
                                            name = "Modern Wireless Headphones",
                                            description =
                                            """
                                            Experience crystal clear audio with these stylish over-ear headphones. Features active noise cancellation, a 
                                            20-hour battery life, and seamless bluetooth connectivity. Perfect for music lovers and professionals alike.
                                            """,
                                            price = BigDecimal("199.99"),
                                            imageUrl = "https://picsum.photos/id/1082/800/600",
                                        )
                                    )
                                )
                            )
                        ),
                        onIntent = { },
                        uiEvents = emptyFlow(),
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )

                    2 -> ProductDetailPane(
                        productId = Long.MAX_VALUE,
                        state = ProductDetailUiState(
                            product = Product(
                                id = Long.MAX_VALUE,
                                name = "Mechanical Keyboard",
                                description = "A high-quality keyboard with satisfying tactile feedback.",
                                price = BigDecimal("129.99"),
                                imageUrl = "https://picsum.photos/id/1082/800/600",
                            ),
                            isLoading = false,
                        ),
                        onIntent = { },
                        uiEvents = emptyFlow(),
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )
                    3 -> EditProductPane(
                        productId = Long.MAX_VALUE,
                        state = EditProductUiState(
                            originalProduct = Product(
                                id = Long.MAX_VALUE,
                                name = "Mechanical Keyboard",
                                description = "A high-quality keyboard with satisfying tactile feedback.",
                                price = BigDecimal("129.99"),
                                imageUrl = "",
                            ),
                            name = "Mechanical Keyboard (Gen 2)",
                            description = "A high-quality keyboard with satisfying tactile feedback.",
                            price = "149.99",
                            isLoading = false,
                        ),
                        onIntent = { },
                        uiEvents = emptyFlow(),
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )
                }
            }
        }
    }
}
