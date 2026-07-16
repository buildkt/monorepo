package com.buildkt.pricetrack.composition

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.mvi.android.showSnackbar
import com.buildkt.pricetrack.domain.repository.PriceRepository
import com.buildkt.pricetrack.domain.repository.ProductRepository
import com.buildkt.pricetrack.domain.repository.SupermarketRepository
import com.buildkt.pricetrack.feature.editprice.EditPriceIntent
import com.buildkt.pricetrack.feature.editprice.EditPriceReducer
import com.buildkt.pricetrack.feature.editprice.editPricePane
import com.buildkt.pricetrack.feature.editprice.loadPriceForm
import com.buildkt.pricetrack.feature.editprice.savePrice
import com.buildkt.pricetrack.feature.editprice.validatePriceAmount
import com.buildkt.pricetrack.feature.editprice.validatePriceSupermarket
import com.buildkt.pricetrack.feature.editproduct.EditProductIntent
import com.buildkt.pricetrack.feature.editproduct.EditProductReducer
import com.buildkt.pricetrack.feature.editproduct.editProductPane
import com.buildkt.pricetrack.feature.editproduct.loadProduct
import com.buildkt.pricetrack.feature.editproduct.saveProduct
import com.buildkt.pricetrack.feature.editproduct.validateProductNames
import com.buildkt.pricetrack.feature.editsupermarket.EditSupermarketIntent
import com.buildkt.pricetrack.feature.editsupermarket.EditSupermarketReducer
import com.buildkt.pricetrack.feature.editsupermarket.editSupermarketPane
import com.buildkt.pricetrack.feature.editsupermarket.loadSupermarket
import com.buildkt.pricetrack.feature.editsupermarket.saveSupermarket
import com.buildkt.pricetrack.feature.editsupermarket.validateSupermarketMapsLink
import com.buildkt.pricetrack.feature.editsupermarket.validateSupermarketName
import com.buildkt.pricetrack.feature.productdetail.ProductDetailIntent
import com.buildkt.pricetrack.feature.productdetail.ProductDetailReducer
import com.buildkt.pricetrack.feature.productdetail.deletePrice
import com.buildkt.pricetrack.feature.productdetail.loadProductDetail
import com.buildkt.pricetrack.feature.productdetail.productDetailPane
import com.buildkt.pricetrack.feature.productdetail.reloadAfterDelete
import com.buildkt.pricetrack.feature.productlist.ProductListIntent
import com.buildkt.pricetrack.feature.productlist.ProductListReducer
import com.buildkt.pricetrack.feature.productlist.ProductListUiState
import com.buildkt.pricetrack.feature.productlist.deleteProduct
import com.buildkt.pricetrack.feature.productlist.loadProducts
import com.buildkt.pricetrack.feature.productlist.productListPane
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListIntent
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListReducer
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListUiState
import com.buildkt.pricetrack.feature.supermarketlist.deleteSupermarket
import com.buildkt.pricetrack.feature.supermarketlist.loadSupermarkets
import com.buildkt.pricetrack.feature.supermarketlist.supermarketListPane

fun NavGraphBuilder.priceTrackFlowNavigation(
    navController: NavController,
    productRepository: ProductRepository,
    supermarketRepository: SupermarketRepository,
    priceRepository: PriceRepository,
    route: String = PriceTrackRoute.navGraphRoute,
) = navigation(
    route = route,
    startDestination = PriceTrackRoute.ProductList.route,
) {
    productListPane(navController, route = PriceTrackRoute.ProductList.route) {
        reducer = ProductListReducer
        sideEffects {
            paneLaunched = loadProducts(repository = productRepository)
            refreshRequested = loadProducts(repository = productRepository)
            addProductClicked = navigateToRoute { _, _ -> PriceTrackRoute.AddProduct.route }
            productClicked =
                navigateToRoute<ProductListUiState, ProductListIntent, ProductListIntent.ProductClicked> { _, intent ->
                    PriceTrackRoute.ProductDetail(productId = intent.productId)
                }
            supermarketsClicked = navigateToRoute { _, _ -> PriceTrackRoute.SupermarketList.route }
            deleteProductClicked = deleteProduct(repository = productRepository)
             deleteProductResultSuccess = loadProducts(repository = productRepository)
             deleteProductResultFailure = showSnackbar(message = "Could not delete product.")
        }
    }

    productDetailPane(navController, route = PriceTrackRoute.ProductDetail.route) {
        reducer = ProductDetailReducer
        sideEffects {
            paneLaunched = loadProductDetail(
                productRepository = productRepository,
                priceRepository = priceRepository,
            )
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
            deletePriceClicked = deletePrice(priceRepository = priceRepository)
            deletePriceResultSuccess = reloadAfterDelete(
                productRepository = productRepository,
                priceRepository = priceRepository,
            )
            deletePriceResultFailure = showSnackbar(message = "Could not delete price.")
        }
    }

    editProductPane(navController, route = PriceTrackRoute.AddProduct.route) {
        reducer = EditProductReducer
        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            nameLocalChanged = validateProductNames
            nameDutchChanged = validateProductNames
            saveClicked = saveProduct(repository = productRepository)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save product.")
        }
    }

    editProductPane(navController, route = PriceTrackRoute.EditProduct.route) {
        reducer = EditProductReducer
        sideEffects {
            paneLaunched = loadProduct(repository = productRepository)
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            nameLocalChanged = validateProductNames
            nameDutchChanged = validateProductNames
            saveClicked = saveProduct(repository = productRepository)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save product.")
        }
    }

    supermarketListPane(navController, route = PriceTrackRoute.SupermarketList.route) {
        reducer = SupermarketListReducer
        sideEffects {
            paneLaunched = loadSupermarkets(repository = supermarketRepository)
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            addSupermarketClicked = navigateToRoute { _, _ -> PriceTrackRoute.AddSupermarket.route }
            supermarketClicked =
                navigateToRoute<SupermarketListUiState, SupermarketListIntent, SupermarketListIntent.SupermarketClicked> { _, intent ->
                    PriceTrackRoute.EditSupermarket(supermarketId = intent.supermarketId)
                }
            deleteSupermarketClicked = deleteSupermarket(repository = supermarketRepository)
            deleteSupermarketResultSuccess = loadSupermarkets(repository = supermarketRepository)
            deleteSupermarketResultFailure = showSnackbar(message = "Could not delete supermarket.")
        }
    }

    editSupermarketPane(navController, route = PriceTrackRoute.AddSupermarket.route) {
        reducer = EditSupermarketReducer
        sideEffects {
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            nameChanged = validateSupermarketName
            mapsLinkChanged = validateSupermarketMapsLink
            saveClicked = saveSupermarket(repository = supermarketRepository)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save supermarket.")
        }
    }

    editSupermarketPane(navController, route = PriceTrackRoute.EditSupermarket.route) {
        reducer = EditSupermarketReducer
        sideEffects {
            paneLaunched = loadSupermarket(repository = supermarketRepository)
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            nameChanged = validateSupermarketName
            mapsLinkChanged = validateSupermarketMapsLink
            saveClicked = saveSupermarket(repository = supermarketRepository)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save supermarket.")
        }
    }

    editPricePane(navController, route = PriceTrackRoute.AddPrice.route) {
        reducer = EditPriceReducer
        sideEffects {
            paneLaunched = loadPriceForm(
                supermarketRepository = supermarketRepository,
                priceRepository = priceRepository,
            )
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            amountChanged = validatePriceAmount
            supermarketSelected = validatePriceSupermarket
            saveClicked = savePrice(priceRepository = priceRepository)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save price.")
        }
    }

    editPricePane(navController, route = PriceTrackRoute.EditPrice.route) {
        reducer = EditPriceReducer
        sideEffects {
            paneLaunched = loadPriceForm(
                supermarketRepository = supermarketRepository,
                priceRepository = priceRepository,
            )
            backClicked = navigateToEvent(event = NavigationEvent.PopBack)
            amountChanged = validatePriceAmount
            supermarketSelected = validatePriceSupermarket
            saveClicked = savePrice(priceRepository = priceRepository)
            saveResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
            saveResultFailure = showSnackbar(message = "Could not save price.")
        }
    }
}

sealed class PriceTrackRoute(val route: String) {
    object ProductList : PriceTrackRoute(route = "pricetrack/products")
    object ProductDetail : PriceTrackRoute(route = "pricetrack/products/{productId}") {
        operator fun invoke(productId: String) = "pricetrack/products/$productId"
    }
    object AddProduct : PriceTrackRoute(route = "pricetrack/products/add")
    object EditProduct : PriceTrackRoute(route = "pricetrack/products/edit/{productId}") {
        operator fun invoke(productId: String) = "pricetrack/products/edit/$productId"
    }
    object SupermarketList : PriceTrackRoute(route = "pricetrack/supermarkets")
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

    companion object {
        const val navGraphRoute = "pricetrack"
    }
}
