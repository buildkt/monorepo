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
import com.buildkt.feature.checkout.CheckoutPane
import com.buildkt.feature.checkout.CheckoutUiState
import com.buildkt.feature.restaurants.domain.MenuItem
import com.buildkt.feature.restaurants.domain.RestaurantInfo
import com.buildkt.feature.restaurants.presentation.RestaurantsPane
import com.buildkt.feature.restaurants.presentation.RestaurantsUiState
import com.buildkt.feature.restaurants.presentation.detail.RestaurantDetailPane
import com.buildkt.feature.restaurants.presentation.detail.RestaurantDetailUiState
import com.buildkt.material3.ExtendedMaterialTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

@Composable
fun DeliveryAppPreviewPane(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    FlowPreview(
        title = stringResource(R.string.delivery_app_preview_title),
        description = stringResource(R.string.delivery_app_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier
    ) {
        ExtendedMaterialTheme(colorScheme) {
            var contentIndex by remember { mutableIntStateOf(value = 1) }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(timeMillis = 2000L) // Duration to show each composable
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
                    1 -> RestaurantsPane(
                        state = RestaurantsUiState(
                            restaurants = flowOf(
                                PagingData.from(
                                    listOf(
                                        RestaurantInfo(
                                            "1",
                                            "Subway",
                                            "url",
                                            "€0.99 Delivery Fee",
                                            "4.4 (490+)",
                                            "10 min"
                                        ),
                                        RestaurantInfo(
                                            "2",
                                            "Bubble House",
                                            "url",
                                            "€1.49 Delivery Fee",
                                            "4.0 (10)",
                                            "18 min"
                                        )

                                    )
                                )
                            )
                        ),
                        onIntent = { },
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )

                    2 -> RestaurantDetailPane(
                        restaurantId = "123",
                        state = RestaurantDetailUiState(
                            isRestaurantInfoLoading = false,
                            menuItems = flowOf(
                                PagingData.from(
                                    listOf(
                                        MenuItem(
                                            "1",
                                            "Fried mandu veggies",
                                            "Delicious crispy Korean dumplings with a vegetable filling. 6 pieces.",
                                            "€4.96",
                                            "€6.20",
                                            "url",
                                            listOf("20% OFF")
                                        )
                                    )
                                )
                            ),
                            restaurantInfo = RestaurantInfo(
                                name = "Gochu Gang | Korean Fried Chicken",
                                rating = "3.3",
                                reviewCount = "100+",
                                deliveryInfo = "€0 Delivery Fee • Uber One • 1.9 km",
                                minOrderValue = "Min. order value for this store is €19.95"
                            ),
                        ),
                        onIntent = { },
                        uiEvents = emptyFlow(),
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )
                    3 -> CheckoutPane(
                        restaurantId = "123",
                        state = CheckoutUiState(
                            isLoading = false,
                            restaurantName = "KFC",
                            restaurantLogoUrl = "https://example.com/kfc_logo.png",
                            restaurantItemCount = 2,
                            deliveryAddress = "Ilpendamstraat 10",
                            phoneNumber = "+31 6 20951908",
                            deliveryTime = "2:30 PM - 2:53 PM",
                            subtotal = "€36.96",
                            marketplaceFee = "€1.49",
                            total = "€38.45",
                            paymentMethod = "iDEAL",
                            paymentMethodLogoUrl = "https://example.com/ideal_logo.png"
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
