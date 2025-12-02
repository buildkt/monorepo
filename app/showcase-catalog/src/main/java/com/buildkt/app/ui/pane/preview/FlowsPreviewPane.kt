package com.buildkt.app.ui.pane.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.app.ui.pane.color.colorSelector
import com.buildkt.app.ui.pane.preview.flow.AddressPreview
import com.buildkt.app.ui.pane.preview.flow.BillingInfoPreview
import com.buildkt.app.ui.pane.preview.flow.CreditCardPreview
import com.buildkt.app.ui.pane.preview.flow.ProfilePreview
import com.buildkt.app.ui.pane.preview.flow.ReviewPreview
import com.buildkt.app.ui.pane.scheme.colorSchemeSelector
import com.buildkt.app.ui.pane.settings.settings
import com.buildkt.app.ui.pane.settings.settingsRoute
import com.buildkt.app.ui.pane.top.topAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlowsPreviewPane(
    state: FlowPreviewUIState,
    onLaunch: (route: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { 5 })
    var openBottomSheet by remember { mutableStateOf(value = false) }
    val appId = when (pagerState.currentPage) {
        0 -> state.review.appId
        1 -> state.creditCard.appId
        2 -> state.billingInfo.appId
        3 -> state.address.appId
        4 -> state.account.appId
        else -> ""
    }

    if (openBottomSheet) {
        ModalBottomSheet(onDismissRequest = { openBottomSheet = false }) {
            val bottomSheetNavController = rememberNavController()

            NavHost(
                navController = bottomSheetNavController,
                startDestination = settingsRoute(appId)
            ) {
                settings(bottomSheetNavController)
                colorSchemeSelector(bottomSheetNavController)
                colorSelector(bottomSheetNavController)
                topAppBar(bottomSheetNavController)
            }
        }
    }

    HorizontalPager(modifier = modifier, state = pagerState) { page ->
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when (page) {
                0 -> ReviewPreview(
                    colorScheme = state.review.colorScheme,
                    topAppBar = state.review.topAppBar,
                    onLaunch = { onLaunch(state.review.appId) },
                    onTheme = { openBottomSheet = true }
                )

                1 -> CreditCardPreview(
                    colorScheme = state.creditCard.colorScheme,
                    onLaunch = { onLaunch(state.creditCard.appId) },
                    onTheme = { openBottomSheet = true }
                )

                2 -> BillingInfoPreview(
                    colorScheme = state.billingInfo.colorScheme,
                    onLaunch = { onLaunch(state.billingInfo.appId) },
                    onTheme = { openBottomSheet = true }
                )

                3 -> AddressPreview(
                    colorScheme = state.address.colorScheme,
                    onLaunch = { onLaunch(state.address.appId) },
                    onTheme = { openBottomSheet = true }
                )

                4 -> ProfilePreview(
                    colorScheme = state.account.colorScheme,
                    onLaunch = { onLaunch(state.account.appId) },
                    onTheme = { openBottomSheet = true }
                )
            }
        }
    }
}
