package com.buildkt.pricetrack.composition.navigation

sealed class PriceTrackRoute(val route: String) {
    object ProductList : PriceTrackRoute(route = "pricetrack/products")
    object ProductSearch : PriceTrackRoute(route = "pricetrack/products/search")
    object ProductDetail : PriceTrackRoute(route = "pricetrack/products/{productId}") {
        operator fun invoke(productId: String) = "pricetrack/products/$productId"
    }

    object AddProduct : PriceTrackRoute(route = "pricetrack/products/add")
    object EditProduct : PriceTrackRoute(route = "pricetrack/products/edit/{productId}") {
        operator fun invoke(productId: String) = "pricetrack/products/edit/$productId"
    }

    object SupermarketList : PriceTrackRoute(route = "pricetrack/supermarkets?isSelectionMode={isSelectionMode}") {
        operator fun invoke(
            isSelectionMode: Boolean = false
        ) = "pricetrack/supermarkets?isSelectionMode=$isSelectionMode"
    }

    object SupermarketDetail : PriceTrackRoute(route = "pricetrack/supermarkets/{supermarketId}") {

        operator fun invoke(supermarketId: String) = "pricetrack/supermarkets/$supermarketId"
    }

    object AddSupermarket : PriceTrackRoute(route = "pricetrack/supermarkets/add")
    object EditSupermarket : PriceTrackRoute(route = "pricetrack/supermarkets/edit/{supermarketId}") {
        operator fun invoke(supermarketId: String) = "pricetrack/supermarkets/edit/$supermarketId"
    }

    object AddPrice : PriceTrackRoute(route = "pricetrack/products/{productId}/prices/add") {
        operator fun invoke(productId: String) = "pricetrack/products/$productId/prices/add"
    }

    object EditPrice : PriceTrackRoute(route = "pricetrack/products/{productId}/prices/edit/{priceId}") {
        operator fun invoke(productId: String, priceId: String) =
            "pricetrack/products/$productId/prices/edit/$priceId"
    }

    object Login : PriceTrackRoute(route = "pricetrack/auth/login")

    object CreateAccount : PriceTrackRoute(route = "pricetrack/auth/create")

    object AccountMenu : PriceTrackRoute(route = "pricetrack/account")

    object AccountDetail : PriceTrackRoute(route = "pricetrack/account/detail")

    companion object {
        const val navGraphRoute = "pricetrack"
    }
}
