package com.buildkt.app.ui.pane.preview

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import com.buildkt.material3.tokens.spacers
import com.buildkt.mvi.MviScreen

@OptIn(ExperimentalMaterial3Api::class)
@MviScreen(
    uiState = FlowPreviewUIState::class,
    intent = FlowPreviewIntent::class,
)
@Composable
fun FlowsShowcaseLandingPane(
    state: FlowPreviewUIState,
    onIntent: (FlowPreviewIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState(pageCount = { 4 })
    var openBottomSheet by remember { mutableStateOf(value = false) }
    val flowRoute = when (pagerState.currentPage) {
        0 -> state.account.flowRoute
        1 -> state.product.flowRoute
        2 -> state.review.flowRoute
        3 -> state.habit.flowRoute
        else -> ""
    }

    if (openBottomSheet) {
        ModalBottomSheet(onDismissRequest = { openBottomSheet = false }) {
            val bottomSheetNavController = rememberNavController()

            NavHost(
                navController = bottomSheetNavController,
                startDestination = ""
            ) {
                // settings(bottomSheetNavController)
                // colorSchemeSelector(bottomSheetNavController)
                // colorSelector(bottomSheetNavController)
            }
        }
    }

    VerticalPager(
        state = pagerState,
        modifier = modifier,
    ) { page ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(all = MaterialTheme.spacers.medium)
        ) {
            when (page) {
                0 -> AccountPreview(
                    colorScheme = state.account.colorScheme,
                    onLaunch = { onIntent(FlowPreviewIntent.LaunchFlow(flowRoute = state.account.flowRoute)) },
                    onTheme = { openBottomSheet = true },
                )

                1 -> ProductPreviewPane(
                    colorScheme = state.product.colorScheme,
                    onLaunch = { onIntent(FlowPreviewIntent.LaunchFlow(flowRoute = state.product.flowRoute)) },
                    onTheme = { openBottomSheet = true },
                )

                2 -> ReviewPreviewPane(
                    colorScheme = state.review.colorScheme,
                    onLaunch = { onIntent(FlowPreviewIntent.LaunchFlow(flowRoute = state.review.flowRoute)) },
                    onTheme = { openBottomSheet = true },
                )

                3 -> HabitPreviewPane(
                    colorScheme = state.habit.colorScheme,
                    onLaunch = { onIntent(FlowPreviewIntent.LaunchFlow(flowRoute = state.habit.flowRoute)) },
                    onTheme = { openBottomSheet = true },
                )
            }
        }
    }
}
