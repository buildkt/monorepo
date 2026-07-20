package com.buildkt.playground.domain

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Train
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.ui.graphics.vector.ImageVector
import com.buildkt.electronics.app.ElectronicsRoute
import com.buildkt.feature.account.AccountRoutes
import com.buildkt.feature.address.AddressRoutes
import com.buildkt.feature.card.presentation.CardRoutes
import com.buildkt.feature.product.ProductRoutes
import com.buildkt.feature.review.presentation.ReviewRoutes
import com.buildkt.feature.signup.AuthRoutes
import com.buildkt.feature.userinfo.UserInfoRoutes
import com.buildkt.pricetrack.composition.navigation.PriceTrackRoute
import com.buildkt.railguide.app.RailGuideRoutes
import com.buildkt.supermarket.app.SupermarketRoutes

enum class FlowSample(val title: String, val description: String, val route: String, val icon: ImageVector,) {
    Account(
        title = "Account",
        description = "User account management with profile and addresses",
        route = AccountRoutes.route,
        icon = Icons.Default.AccountCircle,
    ),
    Address(
        title = "Address",
        description = "Address management flow with CRUD operations",
        route = AddressRoutes.route,
        icon = Icons.Default.Home,
    ),
    Auth(
        title = "Authentication",
        description = "Sign in and sign up flow",
        route = AuthRoutes.route,
        icon = Icons.Default.Login,
    ),
    CreditCard(
        title = "Credit Card",
        description = "Credit card application form flow",
        route = CardRoutes.route,
        icon = Icons.Default.CreditCard,
    ),
    Electronics(
        title = "Electronics Marketplace",
        description = "Browse, sell, and buy electronic devices",
        route = ElectronicsRoute.navGraphRoute,
        icon = Icons.Default.Devices,
    ),
    Product(
        title = "Product",
        description = "Product catalog with listing and details",
        route = ProductRoutes.Companion.route,
        icon = Icons.Default.Storefront,
    ),
    PriceTrack(
        title = "PriceTrack",
        description = "Offline grocery price tracker with Room (bilingual products, supermarket prices)",
        route = PriceTrackRoute.navGraphRoute,
        icon = Icons.Default.TrendingUp,
    ),
    RailGuide(
        title = "Rail Guide",
        description = "Help articles for European rail travel with offline caching",
        route = RailGuideRoutes.GRAPH,
        icon = Icons.Default.Train,
    ),
    Supermarket(
        title = "Supermarket",
        description = "Full e-commerce app with cart, checkout, and orders",
        route = SupermarketRoutes.GRAPH,
        icon = Icons.Default.ShoppingCart,
    ),
    Review(
        title = "Review",
        description = "Product review submission flow",
        route = ReviewRoutes.route,
        icon = Icons.Default.RateReview,
    ),
    UserInfo(
        title = "User Info",
        description = "User information collection flow",
        route = UserInfoRoutes.route,
        icon = Icons.Default.Person,
    ),
}
