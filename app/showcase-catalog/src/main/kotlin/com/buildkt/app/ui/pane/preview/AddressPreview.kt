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
import com.buildkt.app.R
import com.buildkt.feature.address.domain.Address
import com.buildkt.feature.address.presentation.edit.EditAddressPane
import com.buildkt.feature.address.presentation.edit.EditAddressUiState
import com.buildkt.feature.address.presentation.listing.AddressListPane
import com.buildkt.feature.address.presentation.listing.AddressListUiState
import com.buildkt.material3.ExtendedMaterialTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

@Composable
fun AddressPreview(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    FlowPreview(
        title = stringResource(R.string.address_preview_title),
        description = stringResource(R.string.address_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier
    ) {
        ExtendedMaterialTheme(colorScheme) {
            var contentIndex by remember { mutableIntStateOf(value = 1) }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(1800L) // Duration to show each composable
                    contentIndex = contentIndex % 2 + 1
                }
            }

            AnimatedContent(
                targetState = contentIndex,
                transitionSpec = {
                    fadeIn(animationSpec = tween(800)) togetherWith fadeOut(
                        animationSpec = tween(
                            800
                        )
                    )
                },
            ) { index ->
                when (index) {
                    1 -> AddressListPane(
                        state = AddressListUiState(
                            isLoading = false,
                            addresses = flowOf(
                                value = listOf(
                                    AddressListUiState.AddressItem(
                                        address = Address(
                                            id = Long.MAX_VALUE,
                                            street = "Ilpendamstraat 10",
                                            city = "Zaandam",
                                            zip = "1057 JZ",
                                            country = "The Netherlands"
                                        ),
                                        isSelected = true,
                                    ),
                                    AddressListUiState.AddressItem(
                                        address = Address(
                                            id = Long.MAX_VALUE,
                                            street = "Hoefweg 1",
                                            city = "Amsterdam",
                                            zip = "1507 AM",
                                            country = "The Netherlands"
                                        ),
                                        isSelected = false,
                                    )
                                )
                            )
                        ),
                        onIntent = { },
                        uiEvents = emptyFlow(),
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )

                    2 -> EditAddressPane(
                        addressId = Long.MAX_VALUE,
                        state = EditAddressUiState(
                            addressId = Long.MAX_VALUE,
                            street = "Ilpendamstraat 10",
                            city = "Zaandam",
                            zip = "1057 JZ",
                            country = "The Netherlands",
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