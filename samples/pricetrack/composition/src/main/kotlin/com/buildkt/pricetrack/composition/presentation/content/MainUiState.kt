package com.buildkt.pricetrack.composition.presentation.content

import com.buildkt.pricetrack.composition.navigation.PriceTrackRoute

data class MainUiState(
    val isAuthenticated: Boolean? = null,
    val selectedTab: MainTab = MainTab.Products,
    val currentRoute: String? = null,
) {
    val showBottomBar: Boolean
        get() = currentRoute == PriceTrackRoute.ProductList.route || currentRoute == PriceTrackRoute.AccountMenu.route
}

enum class MainTab { Account, Products }
