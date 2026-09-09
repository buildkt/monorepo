package com.buildkt.supermarket.app

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.android.showSnackbar
import com.buildkt.supermarket.feature.auth.LoginIntent
import com.buildkt.supermarket.feature.auth.LoginReducer
import com.buildkt.supermarket.feature.auth.LoginUiState
import com.buildkt.supermarket.feature.cart.CartIntent
import com.buildkt.supermarket.feature.cart.CartReducer
import com.buildkt.supermarket.feature.cart.CartUiState
import com.buildkt.supermarket.feature.cart.cartPane
import com.buildkt.supermarket.feature.checkout.confirmation.ConfirmationReducer
import com.buildkt.supermarket.feature.checkout.confirmation.confirmationPane
import com.buildkt.supermarket.feature.checkout.payment.PaymentReducer
import com.buildkt.supermarket.feature.checkout.payment.paymentPane
import com.buildkt.supermarket.feature.checkout.shipping.ShippingReducer
import com.buildkt.supermarket.feature.checkout.shipping.shippingPane
import com.buildkt.supermarket.feature.checkout.summary.SummaryIntent
import com.buildkt.supermarket.feature.checkout.summary.SummaryReducer
import com.buildkt.supermarket.feature.checkout.summary.SummaryUiState
import com.buildkt.supermarket.feature.checkout.summary.summaryPane
import com.buildkt.supermarket.feature.home.HomeIntent
import com.buildkt.supermarket.feature.home.HomeReducer
import com.buildkt.supermarket.feature.home.HomeUiState
import com.buildkt.supermarket.feature.home.homePane
import com.buildkt.supermarket.feature.orders.OrdersReducer
import com.buildkt.supermarket.feature.orders.ordersPane
import com.buildkt.supermarket.feature.products.ProductsIntent
import com.buildkt.supermarket.feature.products.ProductsReducer
import com.buildkt.supermarket.feature.products.ProductsUiState
import com.buildkt.supermarket.feature.products.productsPane
import com.buildkt.supermarket.feature.profile.ProfileReducer
import com.buildkt.supermarket.feature.profile.profilePane

object SupermarketRoutes {
    const val GRAPH = "supermarket"
    const val HOME = "supermarket/home"
    const val PRODUCTS = "supermarket/products"
    const val CART = "supermarket/cart"
    const val PROFILE = "supermarket/profile"
    const val LOGIN = "supermarket/login"
    const val ORDERS = "supermarket/orders"
    const val SHIPPING = "supermarket/checkout/shipping"
    const val PAYMENT = "supermarket/checkout/payment"
    const val SUMMARY = "supermarket/checkout/summary"
    const val CONFIRMATION = "supermarket/checkout/confirmation/{orderId}"

    fun confirmation(orderId: String) = "supermarket/checkout/confirmation/$orderId"
}

fun NavGraphBuilder.supermarketNavigation(
    navController: NavController,
    route: String = SupermarketRoutes.GRAPH,
) {
    navigation(
        route = route,
        startDestination = SupermarketRoutes.HOME,
    ) {
        homePane(navController, route = SupermarketRoutes.HOME) {
            reducer = HomeReducer

            sideEffects {
                productClicked = navigateToRoute<HomeUiState, HomeIntent, HomeIntent.ProductClicked> { _, intent ->
                    SupermarketRoutes.PRODUCTS
                }
                seeAllClicked = navigateToRoute { _, _ -> SupermarketRoutes.PRODUCTS }
            }
        }

        productsPane(navController, route = SupermarketRoutes.PRODUCTS) {
            reducer = ProductsReducer

            sideEffects {
                addToCartResultSuccess = showSnackbar(message = "Added to cart")
                cartClicked = navigateToRoute { _, _ -> SupermarketRoutes.CART }
            }
        }

        cartPane(navController, route = SupermarketRoutes.CART) {
            reducer = CartReducer

            sideEffects {
                backClicked = navigateToEvent(NavigationEvent.PopBack)
                checkoutClicked = navigateToRoute { _, _ -> SupermarketRoutes.SHIPPING }
                continueShoppingClicked = navigateToRoute { _, _ -> SupermarketRoutes.PRODUCTS }
            }
        }

        profilePane(navController, route = SupermarketRoutes.PROFILE) {
            reducer = ProfileReducer

            sideEffects {
                loginClicked = navigateToRoute { _, _ -> SupermarketRoutes.LOGIN }
                myOrdersClicked = navigateToRoute { _, _ -> SupermarketRoutes.ORDERS }
            }
        }

        loginPane(navController, route = SupermarketRoutes.LOGIN) {
            reducer = LoginReducer

            sideEffects {
                backClicked = navigateToEvent(NavigationEvent.PopBack)
                loginResultSuccess = navigateToEvent(NavigationEvent.PopBack)
                continueAsGuestClicked = navigateToEvent(NavigationEvent.PopBack)
            }
        }

        ordersPane(navController, route = SupermarketRoutes.ORDERS) {
            reducer = OrdersReducer

            sideEffects {
                backClicked = navigateToEvent(NavigationEvent.PopBack)
            }
        }

        shippingPane(navController, route = SupermarketRoutes.SHIPPING) {
            reducer = ShippingReducer

            sideEffects {
                backClicked = navigateToEvent(NavigationEvent.PopBack)
            }
        }

        paymentPane(navController, route = SupermarketRoutes.PAYMENT) {
            reducer = PaymentReducer

            sideEffects {
                backClicked = navigateToEvent(NavigationEvent.PopBack)
            }
        }

        summaryPane(navController, route = SupermarketRoutes.SUMMARY) {
            reducer = SummaryReducer

            sideEffects {
                backClicked = navigateToEvent(NavigationEvent.PopBack)
                editShippingClicked = navigateToRoute { _, _ -> SupermarketRoutes.SHIPPING }
                editPaymentClicked = navigateToRoute { _, _ -> SupermarketRoutes.PAYMENT }
                placeOrderResultSuccess = navigateToRoute<SummaryUiState, SummaryIntent, SummaryIntent.PlaceOrderResult.Success> { _, intent ->
                    SupermarketRoutes.confirmation(intent.orderId)
                }
            }
        }

        confirmationPane(navController, route = SupermarketRoutes.CONFIRMATION) {
            reducer = ConfirmationReducer

            sideEffects {
                continueShoppingClicked = navigateToRoute { _, _ -> SupermarketRoutes.HOME }
                trackOrderClicked = navigateToRoute { _, _ -> SupermarketRoutes.ORDERS }
                viewOrderDetailsClicked = navigateToRoute { _, _ -> SupermarketRoutes.ORDERS }
            }
        }
    }
}
