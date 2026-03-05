package com.buildkt.app.ui.pane.preview

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import com.buildkt.app.DeliveryAppRoute
import com.buildkt.feature.card.presentation.CARD_APPLICATION_ROUTE
import com.buildkt.feature.product.ProductRoutes
import com.buildkt.feature.restaurants.RESTAURANTS_FLOW_ROUTE
import com.buildkt.feature.review.presentation.REVIEW_FLOW_ROUTE
import com.buildkt.flow.account.ACCOUNT_FLOW_ROUTE
import com.buildkt.habit.app.HabitRoute
import com.buildkt.railguide.app.RailGuideRoutes

data class FlowPreviewUIState(
    val account: PreviewUiState = PreviewUiState(flowRoute = ACCOUNT_FLOW_ROUTE),
    val creditCard: PreviewUiState = PreviewUiState(flowRoute = CARD_APPLICATION_ROUTE),
    val product: PreviewUiState = PreviewUiState(flowRoute = ProductRoutes.route),
    val restaurants: PreviewUiState = PreviewUiState(flowRoute = RESTAURANTS_FLOW_ROUTE),
    val review: PreviewUiState = PreviewUiState(flowRoute = REVIEW_FLOW_ROUTE),
    val habit: PreviewUiState = PreviewUiState(flowRoute = HabitRoute.navGraphRoute),
    val railGuide: PreviewUiState = PreviewUiState(flowRoute = RailGuideRoutes.GRAPH),
    val deliveryApp: PreviewUiState = PreviewUiState(flowRoute = DeliveryAppRoute),
)

data class PreviewUiState(
    val flowRoute: String,
    val colorScheme: ColorScheme = lightColorScheme(),
)
