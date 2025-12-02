package com.buildkt.app.ui.pane.preview.flow

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.buildkt.app.R
import com.buildkt.material3.components.PaneAmbientProvider
import com.buildkt.material3.components.ScreenDisplay
import com.buildkt.material3.components.DynamicTopAppBar
import com.buildkt.material3.components.TopAppBar
import com.buildkt.material3.ExtendedMaterialTheme
import com.buildkt.feature.address.AddressPane
import com.buildkt.feature.address.AddressUiState
import com.buildkt.form.billinginfo.presentation.BillingInfoPane
import com.buildkt.form.billinginfo.presentation.BillingInfoUiState
import com.buildkt.flow.account.presentation.AccountPane
import com.buildkt.flow.account.presentation.AccountUiState
import kotlinx.coroutines.delay

@Composable
fun ProfilePreview(
    onLaunch: () -> Unit,
    onTheme: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier
) {
    FlowPreview(
        title = stringResource(R.string.profile_preview_title),
        shortDescription = stringResource(R.string.profile_preview_description),
        onLaunch = onLaunch,
        onTheme = onTheme,
        modifier = modifier.fillMaxSize(),
    ) {
        ExtendedMaterialTheme(colorScheme) {
            PaneAmbientProvider(
                topAppBar = TopAppBar.Default,
                display = ScreenDisplay.Modal
            ) {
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
                        fadeIn(animationSpec = tween(800)) togetherWith fadeOut(
                            animationSpec = tween(800)
                        )
                    },
                ) { index ->
                    when (index) {
                        1 -> AccountPane(
                            state = AccountUiState(),
                            onIntent = { },
                        )
                        2 -> BillingInfoPane(
                            state = BillingInfoUiState(),
                            onIntent = { },
                            topBar = { DynamicTopAppBar(title = "Profile") },
                        )

                        3 -> AddressPane(
                            state = AddressUiState(),
                            onIntent = { },
                            topBar = { DynamicTopAppBar(title = "Profile") }
                        )
                    }
                }
            }
        }
    }
}