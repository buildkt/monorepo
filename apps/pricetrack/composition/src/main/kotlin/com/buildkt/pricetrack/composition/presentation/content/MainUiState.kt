package com.buildkt.pricetrack.composition.presentation.content

data class MainUiState(
    val isAuthenticated: Boolean? = null,
    val selectedTab: MainTab = MainTab.Products,
    val showBottomBar: Boolean = false,
)

enum class MainTab { Account, Products }
