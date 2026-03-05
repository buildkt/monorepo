package com.buildkt.playground.domain

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Train
import androidx.compose.ui.graphics.vector.ImageVector
import com.buildkt.electronics.app.ElectronicsRoute
import com.buildkt.railguide.app.RailGuideRoutes
import com.buildkt.supermarket.app.SupermarketRoutes
import com.buildkt.feature.address.ADDRESS_FLOW_ROUTE
import com.buildkt.feature.card.presentation.CARD_APPLICATION_ROUTE
import com.buildkt.feature.product.ProductRoutes
import com.buildkt.feature.review.presentation.REVIEW_FLOW_ROUTE
import com.buildkt.feature.signup.AUTH_FLOW_ROUTE
import com.buildkt.feature.userinfo.USER_INFO_FLOW_ROUTE
import com.buildkt.flow.account.ACCOUNT_FLOW_ROUTE

enum class FlowSample(
    val title: String,
    val description: String,
    val route: String,
    val icon: ImageVector,
) {
    Account(
        title = "Account",
        description = "User account management with profile and addresses",
        route = ACCOUNT_FLOW_ROUTE,
        icon = Icons.Default.AccountCircle,
    ),
    Address(
        title = "Address",
        description = "Address management flow with CRUD operations",
        route = ADDRESS_FLOW_ROUTE,
        icon = Icons.Default.Home,
    ),
    Auth(
        title = "Authentication",
        description = "Sign in and sign up flow",
        route = AUTH_FLOW_ROUTE,
        icon = Icons.Default.Login,
    ),
    CreditCard(
        title = "Credit Card",
        description = "Credit card application form flow",
        route = CARD_APPLICATION_ROUTE,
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
        route = REVIEW_FLOW_ROUTE,
        icon = Icons.Default.RateReview,
    ),
    UserInfo(
        title = "User Info",
        description = "User information collection flow",
        route = USER_INFO_FLOW_ROUTE,
        icon = Icons.Default.Person,
    ),
}