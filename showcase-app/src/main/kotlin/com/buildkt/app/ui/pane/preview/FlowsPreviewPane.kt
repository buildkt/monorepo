package com.buildkt.app.ui.pane.preview

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.buildkt.material3.components.ScreenScaffold
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@OptIn(ExperimentalMaterial3Api::class)
@MviScreen(
    uiState = FlowPreviewUIState::class,
    intent = FlowPreviewIntent::class,
)
@Composable
fun FlowsPreviewPane(
    state: FlowPreviewUIState,
    onIntent: (FlowPreviewIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenScaffold(
        modifier = modifier,
        title = "Forms",
        floatingActionButton = { },
    ) { paddingValues ->
        val pagerState = rememberPagerState(pageCount = { 4 })
        var openBottomSheet by remember { mutableStateOf(value = false) }
        val flowRoute = when (pagerState.currentPage) {
            0 -> state.account.flowRoute
            1 -> state.address.flowRoute
            2 -> state.product.flowRoute
            3 -> state.review.flowRoute
            else -> ""
        }

        if (openBottomSheet) {
            ModalBottomSheet(onDismissRequest = { openBottomSheet = false }) {
                val bottomSheetNavController = rememberNavController()

                NavHost(
                    navController = bottomSheetNavController,
                    startDestination = ""
                ) {
                //settings(bottomSheetNavController)
                //colorSchemeSelector(bottomSheetNavController)
                // colorSelector(bottomSheetNavController)
                }
            }
        }

        VerticalPager(
            modifier = modifier.padding(paddingValues),
            state = pagerState
        ) { page ->
            when (page) {
                0 -> AccountPreview(
                    colorScheme = state.account.colorScheme,
                    onLaunch = { onIntent(FlowPreviewIntent.LaunchFlow(flowRoute = state.account.flowRoute)) },
                    onTheme = { openBottomSheet = true },
                    modifier = Modifier.padding(all = MaterialTheme.spacers.medium)
                )

                1 -> AddressPreview(
                    colorScheme = state.address.colorScheme,
                    onLaunch = { onIntent(FlowPreviewIntent.LaunchFlow(flowRoute = state.address.flowRoute)) },
                    onTheme = { openBottomSheet = true },
                    modifier = Modifier.padding(all = MaterialTheme.spacers.medium)
                )

                2 -> ProductPreview(
                    colorScheme = state.product.colorScheme,
                    onLaunch = { onIntent(FlowPreviewIntent.LaunchFlow(flowRoute = state.product.flowRoute)) },
                    onTheme = { openBottomSheet = true },
                    modifier = Modifier.padding(all = MaterialTheme.spacers.medium)
                )

                3 -> ReviewPreview(
                    colorScheme = state.review.colorScheme,
                    onLaunch = { onIntent(FlowPreviewIntent.LaunchFlow(flowRoute = state.review.flowRoute)) },
                    onTheme = { openBottomSheet = true },
                    modifier = Modifier.padding(all = MaterialTheme.spacers.medium)
                )
            }
        }
    }
}
