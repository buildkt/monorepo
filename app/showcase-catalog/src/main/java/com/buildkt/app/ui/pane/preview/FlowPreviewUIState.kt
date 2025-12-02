package com.buildkt.app.ui.pane.preview

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.lightColorScheme
import com.buildkt.material3.components.TopAppBar

data class FlowPreviewUIState(
    val review: PreviewUiState,
    val creditCard: PreviewUiState,
    val billingInfo: PreviewUiState,
    val address: PreviewUiState,
    val account: PreviewUiState,
)

data class PreviewUiState(
    val appId: String,
    val colorScheme: ColorScheme = lightColorScheme(),
    val topAppBar: TopAppBar = TopAppBar.Default,
)
