package com.buildkt.electronics.app

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.electronics.domain.repository.FavoriteRepository
import com.buildkt.electronics.domain.repository.OrderRepository
import com.buildkt.electronics.domain.repository.ProductRepository
import com.buildkt.electronics.domain.repository.SettingsRepository
import com.buildkt.electronics.domain.repository.UserRepository
import com.buildkt.electronics.feature.auth.AuthReducer
import com.buildkt.electronics.feature.auth.authenticate
import com.buildkt.electronics.feature.auth.authPane
import com.buildkt.electronics.feature.auth.validateConfirmPassword
import com.buildkt.electronics.feature.auth.validateEmail
import com.buildkt.electronics.feature.auth.validateName
import com.buildkt.electronics.feature.auth.validatePassword
import com.buildkt.electronics.feature.checkout.CheckoutReducer
import com.buildkt.electronics.feature.checkout.checkoutPane
import com.buildkt.electronics.feature.checkout.loadCheckoutData
import com.buildkt.electronics.feature.checkout.placeOrder
import com.buildkt.electronics.feature.createpublication.CreatePublicationReducer
import com.buildkt.electronics.feature.createpublication.checkAuthForPublication
import com.buildkt.electronics.feature.createpublication.createPublicationPane
import com.buildkt.electronics.feature.createpublication.publishProduct
import com.buildkt.electronics.feature.createpublication.validateDescription
import com.buildkt.electronics.feature.createpublication.validatePrice
import com.buildkt.electronics.feature.detail.DetailReducer
import com.buildkt.electronics.feature.detail.detailPane
import com.buildkt.electronics.feature.detail.loadProductDetail
import com.buildkt.electronics.feature.detail.toggleDetailFavorite
import com.buildkt.electronics.feature.listing.ListingReducer
import com.buildkt.electronics.feature.listing.listingPane
import com.buildkt.electronics.feature.listing.loadProducts
import com.buildkt.electronics.feature.listing.toggleFavorite
import com.buildkt.electronics.feature.profile.ProfileReducer
import com.buildkt.electronics.feature.profile.loadProfile
import com.buildkt.electronics.feature.profile.logout
import com.buildkt.electronics.feature.profile.observeLanguage
import com.buildkt.electronics.feature.profile.observeThemeMode
import com.buildkt.electronics.feature.profile.profilePane
import com.buildkt.electronics.feature.profile.saveLanguage
import com.buildkt.electronics.feature.profile.saveThemeMode
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.parallelSideEffect
import com.buildkt.electronics.feature.createpublication.validateName as validatePublicationName

sealed class ElectronicsRoute(val route: String) {

    data object Auth : ElectronicsRoute("electronics/auth")

    data object Listing : ElectronicsRoute("electronics/listing")

    data object Detail : ElectronicsRoute("electronics/detail/{productId}") {
        operator fun invoke(productId: String) = "electronics/detail/$productId"
    }

    data object Checkout : ElectronicsRoute("electronics/checkout/{productId}") {
        operator fun invoke(productId: String) = "electronics/checkout/$productId"
    }

    data object CreatePublication : ElectronicsRoute("electronics/create")

    data object Profile : ElectronicsRoute("electronics/profile")

    companion object {
        const val navGraphRoute = "electronics"
    }
}

fun NavGraphBuilder.electronicsNavigation(
    navController: NavController,
    productRepository: ProductRepository,
    orderRepository: OrderRepository,
    userRepository: UserRepository,
    favoriteRepository: FavoriteRepository,
    settingsRepository: SettingsRepository,
    startWithAuth: Boolean = false,
) = navigation(
    route = ElectronicsRoute.navGraphRoute,
    startDestination = if (startWithAuth) ElectronicsRoute.Auth.route else ElectronicsRoute.Listing.route,
) {
    authPane(navController, route = ElectronicsRoute.Auth.route) {
        reducer = AuthReducer

        sideEffects {
            backClicked = navigateToEvent(NavigationEvent.PopBack)
            nameChanged = validateName
            emailChanged = validateEmail
            passwordChanged = validatePassword
            confirmPasswordChanged = validateConfirmPassword
            submitClicked = authenticate(userRepository)
            authResultSuccess = navigateToRoute { _, _ -> ElectronicsRoute.Listing.route }
            skipClicked = navigateToRoute { _, _ -> ElectronicsRoute.Listing.route }
        }
    }

    listingPane(navController, route = ElectronicsRoute.Listing.route) {
        reducer = ListingReducer

        sideEffects {
            paneLaunched = loadProducts(productRepository, favoriteRepository, userRepository)
            favoriteToggled = toggleFavorite(favoriteRepository, userRepository)
            productClicked = navigateToRoute { _, intent ->
                ElectronicsRoute.Detail(
                    (intent as com.buildkt.electronics.feature.listing.ListingIntent.ProductClicked).productId
                )
            }
            buyClicked = navigateToRoute { _, intent ->
                ElectronicsRoute.Checkout(
                    (intent as com.buildkt.electronics.feature.listing.ListingIntent.BuyClicked).productId
                )
            }
            createPublicationTabClicked = navigateToRoute { _, _ -> ElectronicsRoute.CreatePublication.route }
            profileTabClicked = navigateToRoute { _, _ -> ElectronicsRoute.Profile.route }
        }
    }

    detailPane(navController, route = ElectronicsRoute.Detail.route) {
        reducer = DetailReducer

        sideEffects {
            paneLaunched = loadProductDetail(productRepository, favoriteRepository, userRepository)
            backClicked = navigateToEvent(NavigationEvent.PopBack)
            favoriteToggled = toggleDetailFavorite(favoriteRepository, userRepository)
            buyClicked = navigateToRoute { state, _ ->
                state.product?.let { ElectronicsRoute.Checkout(it.id) }
                    ?: ElectronicsRoute.Listing.route
            }
        }
    }

    checkoutPane(navController, route = ElectronicsRoute.Checkout.route) {
        reducer = CheckoutReducer

        sideEffects {
            loadCheckoutInfo = loadCheckoutData(productRepository, userRepository)
            backClicked = navigateToEvent(NavigationEvent.PopBack)
            placeOrderClicked = placeOrder(
                productRepository,
                orderRepository,
                userRepository,
                "", // Product ID will be passed via state
            )
            placeOrderResultSuccess = navigateToEvent(
                NavigationEvent.PopUpTo(route = ElectronicsRoute.Listing.route)
            )
        }
    }

    createPublicationPane(navController, route = ElectronicsRoute.CreatePublication.route) {
        reducer = CreatePublicationReducer

        sideEffects {
            paneLaunched = checkAuthForPublication(userRepository)
            nameChanged = validatePublicationName
            descriptionChanged = validateDescription
            priceChanged = validatePrice
            publishClicked = publishProduct(productRepository, userRepository)
            publishResultSuccess = navigateToEvent(
                NavigationEvent.PopUpTo(route = ElectronicsRoute.Listing.route)
            )
            listingTabClicked = navigateToRoute { _, _ -> ElectronicsRoute.Listing.route }
            profileTabClicked = navigateToRoute { _, _ -> ElectronicsRoute.Profile.route }
            requiresAuth = navigateToRoute { _, _ -> ElectronicsRoute.Auth.route }
        }
    }

    profilePane(navController, route = ElectronicsRoute.Profile.route) {
        reducer = ProfileReducer

        sideEffects {
            paneLaunched = parallelSideEffect(
                loadProfile(userRepository, favoriteRepository, orderRepository, productRepository),
                observeThemeMode(settingsRepository),
                observeLanguage(settingsRepository),
            )
            themeModeSelected = saveThemeMode(settingsRepository)
            languageSelected = saveLanguage(settingsRepository)
            logoutClicked = logout(userRepository)
            loginClicked = navigateToRoute { _, _ -> ElectronicsRoute.Auth.route }
            listingTabClicked = navigateToRoute { _, _ -> ElectronicsRoute.Listing.route }
            createPublicationTabClicked = navigateToRoute { _, _ -> ElectronicsRoute.CreatePublication.route }
        }
    }
}
