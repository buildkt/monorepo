package com.buildkt.supermarket.app

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.navigation
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.android.showSnackbar
import com.buildkt.supermarket.domain.Address
import com.buildkt.supermarket.domain.DeliveryMethod
import com.buildkt.supermarket.domain.PaymentMethod
import com.buildkt.supermarket.domain.repository.AddressRepository
import com.buildkt.supermarket.domain.repository.CartRepository
import com.buildkt.supermarket.domain.repository.OrderRepository
import com.buildkt.supermarket.domain.repository.PaymentMethodRepository
import com.buildkt.supermarket.domain.repository.ProductRepository
import com.buildkt.supermarket.domain.repository.PromotionRepository
import com.buildkt.supermarket.domain.repository.UserRepository
import com.buildkt.supermarket.feature.auth.LoginIntent
import com.buildkt.supermarket.feature.auth.LoginReducer
import com.buildkt.supermarket.feature.auth.loginPane
import com.buildkt.supermarket.feature.auth.performLogin
import com.buildkt.supermarket.feature.cart.CartIntent
import com.buildkt.supermarket.feature.cart.CartReducer
import com.buildkt.supermarket.feature.cart.cartPane
import com.buildkt.supermarket.feature.cart.decreaseQuantity
import com.buildkt.supermarket.feature.cart.increaseQuantity
import com.buildkt.supermarket.feature.cart.observeCart
import com.buildkt.supermarket.feature.cart.removeItem
import com.buildkt.supermarket.feature.checkout.confirmation.ConfirmationIntent
import com.buildkt.supermarket.feature.checkout.confirmation.ConfirmationReducer
import com.buildkt.supermarket.feature.checkout.confirmation.confirmationPane
import com.buildkt.supermarket.feature.checkout.confirmation.loadOrderDetails
import com.buildkt.supermarket.feature.checkout.payment.PaymentIntent
import com.buildkt.supermarket.feature.checkout.payment.PaymentReducer
import com.buildkt.supermarket.feature.checkout.payment.loadPaymentMethods
import com.buildkt.supermarket.feature.checkout.payment.paymentPane
import com.buildkt.supermarket.feature.checkout.payment.saveNewCard
import com.buildkt.supermarket.feature.checkout.shipping.ShippingIntent
import com.buildkt.supermarket.feature.checkout.shipping.ShippingReducer
import com.buildkt.supermarket.feature.checkout.shipping.loadAddresses
import com.buildkt.supermarket.feature.checkout.shipping.saveNewAddress
import com.buildkt.supermarket.feature.checkout.shipping.shippingPane
import com.buildkt.supermarket.feature.checkout.summary.SummaryIntent
import com.buildkt.supermarket.feature.checkout.summary.SummaryReducer
import com.buildkt.supermarket.feature.checkout.summary.applyPromoCode
import com.buildkt.supermarket.feature.checkout.summary.loadSummary
import com.buildkt.supermarket.feature.checkout.summary.placeOrder
import com.buildkt.supermarket.feature.checkout.summary.summaryPane
import com.buildkt.supermarket.feature.home.HomeIntent
import com.buildkt.supermarket.feature.home.HomeReducer
import com.buildkt.supermarket.feature.home.homePane
import com.buildkt.supermarket.feature.home.loadHomeContent
import com.buildkt.supermarket.feature.orders.OrdersIntent
import com.buildkt.supermarket.feature.orders.OrdersReducer
import com.buildkt.supermarket.feature.orders.loadOrders
import com.buildkt.supermarket.feature.orders.ordersPane
import com.buildkt.supermarket.feature.products.ProductsIntent
import com.buildkt.supermarket.feature.products.ProductsReducer
import com.buildkt.supermarket.feature.products.addToCart
import com.buildkt.supermarket.feature.products.loadProductDetail
import com.buildkt.supermarket.feature.products.loadProducts
import com.buildkt.supermarket.feature.products.productsPane
import com.buildkt.supermarket.feature.profile.ProfileIntent
import com.buildkt.supermarket.feature.profile.ProfileReducer
import com.buildkt.supermarket.feature.profile.loadUserProfile
import com.buildkt.supermarket.feature.profile.performLogout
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

class CheckoutState {
    var selectedAddress: Address? = null
    var selectedDeliveryMethod: DeliveryMethod = DeliveryMethod.STANDARD
    var selectedPaymentMethod: PaymentMethod? = null
}

fun NavGraphBuilder.supermarketNavigation(
    navController: NavController,
    productRepository: ProductRepository,
    cartRepository: CartRepository,
    promotionRepository: PromotionRepository,
    orderRepository: OrderRepository,
    addressRepository: AddressRepository,
    paymentMethodRepository: PaymentMethodRepository,
    userRepository: UserRepository,
    route: String = SupermarketRoutes.GRAPH,
) {
    val checkoutState = CheckoutState()

    navigation(
        route = route,
        startDestination = SupermarketRoutes.HOME,
    ) {
        homePane(navController, route = SupermarketRoutes.HOME) {
            reducer = HomeReducer

            sideEffects {
                paneLaunched = loadHomeContent(userRepository, promotionRepository, productRepository)
                refresh = loadHomeContent(userRepository, promotionRepository, productRepository)
                productClicked = navigateToRoute { _, intent ->
                    if (intent is HomeIntent.ProductClicked) {
                        SupermarketRoutes.PRODUCTS
                    } else "null"
                }
                seeAllClicked = navigateToRoute { _, _ -> SupermarketRoutes.PRODUCTS }
            }
        }

        productsPane(navController, route = SupermarketRoutes.PRODUCTS) {
            reducer = ProductsReducer

            sideEffects {
                paneLaunched = loadProducts(productRepository)
                searchQueryChanged = loadProducts(productRepository)
                categorySelected = loadProducts(productRepository)
                productClicked = loadProductDetail(productRepository)
                addToCartClicked = addToCart(cartRepository)
                addToCartResultSuccess = showSnackbar(message = "Added to cart")
                cartClicked = navigateToRoute { _, _ -> SupermarketRoutes.CART }
            }
        }

        cartPane(navController, route = SupermarketRoutes.CART) {
            reducer = CartReducer

            sideEffects {
                paneLaunched = observeCart(cartRepository)
                backClicked = navigateToEvent(NavigationEvent.PopBack)
                quantityIncreased = increaseQuantity(cartRepository)
                quantityDecreased = decreaseQuantity(cartRepository)
                removeItemClicked = removeItem(cartRepository)
                checkoutClicked = navigateToRoute { _, _ -> SupermarketRoutes.SHIPPING }
                continueShoppingClicked = navigateToRoute { _, _ -> SupermarketRoutes.PRODUCTS }
            }
        }

        profilePane(navController, route = SupermarketRoutes.PROFILE) {
            reducer = ProfileReducer

            sideEffects {
                paneLaunched = loadUserProfile(userRepository)
                loginClicked = navigateToRoute { _, _ -> SupermarketRoutes.LOGIN }
                confirmLogout = performLogout(userRepository)
                myOrdersClicked = navigateToRoute { _, _ -> SupermarketRoutes.ORDERS }
            }
        }

        loginPane(navController, route = SupermarketRoutes.LOGIN) {
            reducer = LoginReducer

            sideEffects {
                backClicked = navigateToEvent(NavigationEvent.PopBack)
                loginClicked = performLogin(userRepository)
                loginResultSuccess = navigateToEvent(NavigationEvent.PopBack)
                continueAsGuestClicked = navigateToEvent(NavigationEvent.PopBack)
            }
        }

        ordersPane(navController, route = SupermarketRoutes.ORDERS) {
            reducer = OrdersReducer

            sideEffects {
                paneLaunched = loadOrders(orderRepository)
                refresh = loadOrders(orderRepository)
                backClicked = navigateToEvent(NavigationEvent.PopBack)
            }
        }

        shippingPane(navController, route = SupermarketRoutes.SHIPPING) {
            reducer = ShippingReducer

            sideEffects {
                paneLaunched = loadAddresses(addressRepository)
                backClicked = navigateToEvent(NavigationEvent.PopBack)
//                continueClicked = { state, _ ->
//                    checkoutState.selectedAddress = state.selectedAddress?.address
//                    checkoutState.selectedDeliveryMethod = state.deliveryMethod
//                    if (state.showAddressForm && state.isFormValid) {
//                        saveNewAddress(addressRepository).invoke(state, ShippingIntent.ContinueClicked)
//                    } else {
//                        navigateToRoute<ShippingIntent> { _, _ -> SupermarketRoutes.PAYMENT }.invoke(state, ShippingIntent.ContinueClicked)
//                    }
//                }
            }
        }

        paymentPane(navController, route = SupermarketRoutes.PAYMENT) {
            reducer = PaymentReducer

            sideEffects {
                paneLaunched = loadPaymentMethods(paymentMethodRepository)
                backClicked = navigateToEvent(NavigationEvent.PopBack)
//                continueClicked = { state, _ ->
//                    val selectedMethod = state.savedPaymentMethods.find { it.id == state.selectedPaymentMethodId }
//                    checkoutState.selectedPaymentMethod = selectedMethod?.paymentMethod
//                    if (state.showCardForm && state.isFormValid && state.saveCard) {
//                        saveNewCard(paymentMethodRepository).invoke(state, PaymentIntent.ContinueClicked)
//                    } else {
//                        navigateToRoute<PaymentIntent> { _, _ -> SupermarketRoutes.SUMMARY }.invoke(state, PaymentIntent.ContinueClicked)
//                    }
//                }
            }
        }

        summaryPane(navController, route = SupermarketRoutes.SUMMARY) {
            reducer = SummaryReducer

            sideEffects {
                paneLaunched = loadSummary(
                    cartRepository,
                    checkoutState.selectedAddress,
                    checkoutState.selectedDeliveryMethod,
                    checkoutState.selectedPaymentMethod,
                )
                backClicked = navigateToEvent(NavigationEvent.PopBack)
                editShippingClicked = navigateToRoute { _, _ -> SupermarketRoutes.SHIPPING }
                editPaymentClicked = navigateToRoute { _, _ -> SupermarketRoutes.PAYMENT }
                applyPromoCode = applyPromoCode()
                placeOrderClicked = placeOrder(orderRepository, cartRepository, userRepository)
//                placeOrderResultSuccess = navigateToRoute { _, intent ->
//                    if (intent is SummaryIntent.PlaceOrderResult.Success) {
//                        SupermarketRoutes.confirmation(intent.orderId)
//                    } else null
//                }
            }
        }

        confirmationPane(
            navController,
            route = SupermarketRoutes.CONFIRMATION,
//            arguments = listOf(
//                navArgument("orderId") { type = NavType.StringType }
//            ),
        ) { //backStackEntry ->
            val orderId = "12"// backStackEntry.arguments?.getString("orderId") ?: ""

            reducer = ConfirmationReducer

            sideEffects {
                paneLaunched = loadOrderDetails(orderRepository, orderId)
                continueShoppingClicked = navigateToRoute { _, _ -> SupermarketRoutes.HOME }
                trackOrderClicked = navigateToRoute { _, _ -> SupermarketRoutes.ORDERS }
                viewOrderDetailsClicked = navigateToRoute { _, _ -> SupermarketRoutes.ORDERS }
            }
        }
    }
}
