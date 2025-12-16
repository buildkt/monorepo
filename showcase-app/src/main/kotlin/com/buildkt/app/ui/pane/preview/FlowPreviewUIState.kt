package com.buildkt.app.ui.pane.preview

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import com.buildkt.feature.address.ADDRESS_FLOW_ROUTE
import com.buildkt.feature.card.presentation.CARD_APPLICATION_ROUTE
import com.buildkt.feature.product.ProductRoutes
import com.buildkt.feature.restaurants.RESTAURANTS_FLOW_ROUTE
import com.buildkt.feature.review.presentation.REVIEW_FLOW_ROUTE
import com.buildkt.flow.account.ACCOUNT_FLOW_ROUTE

data class FlowPreviewUIState(
    val account: PreviewUiState = PreviewUiState(flowRoute = ACCOUNT_FLOW_ROUTE),
    val address: PreviewUiState = PreviewUiState(flowRoute = ADDRESS_FLOW_ROUTE),
    val creditCard: PreviewUiState = PreviewUiState(flowRoute = CARD_APPLICATION_ROUTE),
    val product: PreviewUiState = PreviewUiState(flowRoute = ProductRoutes.route),
    val restaurants: PreviewUiState = PreviewUiState(flowRoute = RESTAURANTS_FLOW_ROUTE),
    val review: PreviewUiState = PreviewUiState(flowRoute = REVIEW_FLOW_ROUTE),
)

data class PreviewUiState(
    val flowRoute: String,
    val colorScheme: ColorScheme = lightColorScheme(),
)
