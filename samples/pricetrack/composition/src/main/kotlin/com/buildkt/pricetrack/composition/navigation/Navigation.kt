package com.buildkt.pricetrack.composition.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.android.showSnackbar
import com.buildkt.pricetrack.feature.editprice.EditPriceReducer
import com.buildkt.pricetrack.feature.editprice.editPricePane
import com.buildkt.pricetrack.feature.editproduct.EditProductReducer
import com.buildkt.pricetrack.feature.editproduct.editProductPane
import com.buildkt.pricetrack.feature.editsupermarket.EditSupermarketReducer
import com.buildkt.pricetrack.feature.editsupermarket.editSupermarketPane
import com.buildkt.pricetrack.feature.productdetail.ProductDetailIntent
import com.buildkt.pricetrack.feature.productdetail.ProductDetailReducer
import com.buildkt.pricetrack.feature.productdetail.productDetailPane
import com.buildkt.pricetrack.feature.productlist.ProductListIntent
import com.buildkt.pricetrack.feature.productlist.ProductListReducer
import com.buildkt.pricetrack.feature.productlist.ProductListUiState
import com.buildkt.pricetrack.feature.productlist.productListPane
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListIntent
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListReducer
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListUiState
import com.buildkt.pricetrack.feature.supermarketlist.supermarketListPane

internal fun NavGraphBuilder.priceTrackNavigation(
    navController: NavController,
    route: String = PriceTrackRoute.navGraphRoute,
) = navigation(
    route = route,
    startDestination = PriceTrackRoute.ProductList.route,
) {
    productListPane(navController, route = PriceTrackRoute.ProductList.route) {
        reducer = ProductListReducer

        sideEffects {
            addProductClicked = navigateToRoute { _, _ -> PriceTrackRoute.AddProduct.route }
            productClicked = navigateToRoute<ProductListUiState, ProductListIntent, ProductListIntent.ProductClicked> { _, intent ->
                PriceTrackRoute.ProductDetail(productId = intent.productId)
            }
            supermarketsClicked = navigateToRoute { _, _ -> PriceTrackRoute.SupermarketList.route }
        }
    }

    productDetailPane(navController, route = PriceTrackRoute.ProductDetail.route) {
        reducer = ProductDetailReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            editProductClicked = navigateToRoute { state, _ ->
                PriceTrackRoute.EditProduct(productId = state.product?.id.orEmpty())
            }
            addPriceClicked = navigateToRoute { state, _ ->
                PriceTrackRoute.AddPrice(productId = state.product?.id.orEmpty())
            }
            editPriceClicked = navigateToRoute { state, intent ->
                val productId = state.product?.id.orEmpty()
                val priceId = (intent as ProductDetailIntent.EditPriceClicked).priceId
                PriceTrackRoute.EditPrice(productId = productId, priceId = priceId)
            }
            deletePriceResultFailure = showSnackbar(message = "Could not delete price.")

            deleteProductResultFailure = showSnackbar(message = "Could not delete product.")
        }
    }

    editProductPane(navController, route = PriceTrackRoute.AddProduct.route) {
        reducer = EditProductReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save product.")
        }
    }

    editProductPane(navController, route = PriceTrackRoute.EditProduct.route) {
        reducer = EditProductReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save product.")
        }
    }

    supermarketListPane(navController, route = PriceTrackRoute.SupermarketList.route) {
        reducer = SupermarketListReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            addSupermarketClicked = navigateToRoute { _, _ -> PriceTrackRoute.AddSupermarket.route }
            supermarketClicked = navigateToRoute<SupermarketListUiState, SupermarketListIntent, SupermarketListIntent.SupermarketClicked> { _, intent ->
                PriceTrackRoute.EditSupermarket(supermarketId = intent.supermarketId)
            }
            deleteSupermarketResultFailure = showSnackbar(message = "Could not delete supermarket.")
        }
    }

    editSupermarketPane(navController, route = PriceTrackRoute.AddSupermarket.route) {
        reducer = EditSupermarketReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save supermarket.")
        }
    }

    editSupermarketPane(navController, route = PriceTrackRoute.EditSupermarket.route) {
        reducer = EditSupermarketReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save supermarket.")
        }
    }

    editPricePane(navController, route = PriceTrackRoute.AddPrice.route) {
        reducer = EditPriceReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save price.")
        }
    }

    editPricePane(navController, route = PriceTrackRoute.EditPrice.route) {
        reducer = EditPriceReducer

        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save price.")
        }
    }
}
