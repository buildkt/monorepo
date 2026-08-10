package com.buildkt.pricetrack.composition.presentation.content

data class MainUiState(
    val isAuthenticated: Boolean = false,
    val selectedTab: MainTab = MainTab.Products,
)

enum class MainTab { Account, Products }
