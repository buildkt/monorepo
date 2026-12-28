package com.buildkt.pricetrack.composition.presentation.content

data class MainUiState(
    val isAuthenticated: Boolean? = null,
    val selectedTab: MainTab = MainTab.Products,
    val showBottomBar: Boolean = false,
    /** The URL that opened the app, waiting for the navigation graph to exist. */
    val pendingLink: String? = null,
)

enum class MainTab { Account, Products }
