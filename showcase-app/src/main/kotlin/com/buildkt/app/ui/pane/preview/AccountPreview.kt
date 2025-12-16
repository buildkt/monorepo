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
import com.buildkt.feature.address.presentation.create.CreateAddressPane
import com.buildkt.feature.address.presentation.create.CreateAddressUiState
import com.buildkt.feature.address.presentation.listing.AddressListPane
import com.buildkt.feature.address.presentation.listing.AddressListUiState
import com.buildkt.feature.userinfo.presentation.UserInfoPane
import com.buildkt.feature.userinfo.presentation.UserInfoUiState
import com.buildkt.flow.account.presentation.ProfilePane
import com.buildkt.flow.account.presentation.ProfileUiState
import com.buildkt.material3.ExtendedMaterialTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf

@Composable
fun AccountPreview(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    FlowPreview(
        title = stringResource(R.string.account_preview_title),
        description = stringResource(R.string.account_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier
    ) {
        ExtendedMaterialTheme(colorScheme) {
            var contentIndex by remember { mutableIntStateOf(value = 1) }

            LaunchedEffect(Unit) {
                while (true) {
                    delay(1800L) // Duration to show each composable
                    contentIndex = contentIndex % 4 + 1
                }
            }

            AnimatedContent(
                targetState = contentIndex,
                transitionSpec = {
                    fadeIn(animationSpec = tween(durationMillis = 1000)) togetherWith fadeOut(animationSpec = tween(durationMillis = 1000))
                },
            ) { index ->
                when (index) {
                    1 -> ProfilePane(
                        state = ProfileUiState(),
                        onIntent = { },
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )

                    2 -> AddressListPane(
                        state = AddressListUiState(
                            isLoading = false,
                            addresses = flowOf(
                                value = listOf(
                                    AddressListUiState.AddressItem(
                                        address = Address(
                                            id = Long.MIN_VALUE,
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
                    3 -> CreateAddressPane(
                        state = CreateAddressUiState(
                            street = "Ilpendamstraat 10",
                            city = "Zaandam",
                        ),
                        onIntent = { },
                        uiEvents = emptyFlow(),
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )
                    4 -> UserInfoPane(
                        state = UserInfoUiState(
                            firstName = "John",
                            lastName = "Doe",
                            isLoading = false,
                        ),
                        onIntent = { },
                        modifier = Modifier.consumeWindowInsets(ScaffoldDefaults.contentWindowInsets)
                    )
                }
            }
        }
    }
}
