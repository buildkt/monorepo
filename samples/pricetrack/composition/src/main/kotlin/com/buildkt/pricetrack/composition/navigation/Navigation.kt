package com.buildkt.pricetrack.composition.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.navigation
import com.buildkt.mvi.android.NavigationEvent
import com.buildkt.mvi.android.navigateToEvent
import com.buildkt.mvi.android.navigateToRoute
import com.buildkt.pricetrack.composition.presentation.content.MainTab
import com.buildkt.pricetrack.feature.accountdetail.AccountDetailReducer
import com.buildkt.pricetrack.feature.accountdetail.accountDetailPane
import com.buildkt.pricetrack.feature.accountmenu.AccountMenuReducer
import com.buildkt.pricetrack.feature.accountmenu.accountMenuPane
import com.buildkt.pricetrack.feature.authenticationcreate.CreateAccountReducer
import com.buildkt.pricetrack.feature.authenticationcreate.createAccountPane
import com.buildkt.pricetrack.feature.authenticationlogin.LoginReducer
import com.buildkt.pricetrack.feature.authenticationlogin.loginPane
import com.buildkt.pricetrack.feature.priceform.PriceFormReducer
import com.buildkt.pricetrack.feature.priceform.PriceFormSavedState
import com.buildkt.pricetrack.feature.priceform.priceFormPane
import com.buildkt.pricetrack.feature.productdetail.ProductDetailIntent
import com.buildkt.pricetrack.feature.productdetail.ProductDetailReducer
import com.buildkt.pricetrack.feature.productdetail.ProductDetailUiState
import com.buildkt.pricetrack.feature.productdetail.productDetailPane
import com.buildkt.pricetrack.feature.productform.ProductFormReducer
import com.buildkt.pricetrack.feature.productform.productFormPane
import com.buildkt.pricetrack.feature.productlist.ProductListIntent
import com.buildkt.pricetrack.feature.productlist.ProductListReducer
import com.buildkt.pricetrack.feature.productlist.ProductListSavedState
import com.buildkt.pricetrack.feature.productlist.ProductListUiState
import com.buildkt.pricetrack.feature.productlist.productListPane
import com.buildkt.pricetrack.feature.productsearch.ProductSearchIntent
import com.buildkt.pricetrack.feature.productsearch.ProductSearchReducer
import com.buildkt.pricetrack.feature.productsearch.ProductSearchUiState
import com.buildkt.pricetrack.feature.productsearch.productSearchPane
import com.buildkt.pricetrack.feature.supermarketdetail.SupermarketDetailReducer
import com.buildkt.pricetrack.feature.supermarketdetail.SupermarketDetailUiState
import com.buildkt.pricetrack.feature.supermarketdetail.supermarketDetailPane
import com.buildkt.pricetrack.feature.supermarketform.SupermarketFormReducer
import com.buildkt.pricetrack.feature.supermarketform.supermarketFormPane
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListIntent
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListReducer
import com.buildkt.pricetrack.feature.supermarketlist.SupermarketListUiState
import com.buildkt.pricetrack.feature.supermarketlist.supermarketListPane

internal fun NavGraphBuilder.priceTrackNavigation(
    navController: NavController,
    isUserAuthenticated: Boolean,
    selectedTab: MainTab,
    route: String = PriceTrackRoute.navGraphRoute
) = navigation(
    route = route,
    startDestination = when (isUserAuthenticated) {
        true -> when (selectedTab) {
            MainTab.Products -> PriceTrackRoute.ProductList.route
            MainTab.Account -> PriceTrackRoute.AccountMenu.route
        }
        false -> PriceTrackRoute.Login.route
    },
) {
    accountMenuPane(navController, route = PriceTrackRoute.AccountMenu.route) {
        reducer = AccountMenuReducer

        sideEffects {
            viewProfileClicked = navigateToRoute { _, _ -> PriceTrackRoute.AccountDetail.route }
        }
    }

    accountDetailPane(navController, route = PriceTrackRoute.AccountDetail.route) {
        reducer = AccountDetailReducer

        sideEffects {
            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    createAccountPane(navController, route = PriceTrackRoute.CreateAccount.route) {
        reducer = CreateAccountReducer

        sideEffects {
            createAccountResultSuccess = navigateToRoute { _, _ -> PriceTrackRoute.ProductList.route }

            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)

            navigateToLogin = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    loginPane(navController, route = PriceTrackRoute.Login.route) {
        reducer = LoginReducer

        sideEffects {
            navigateToCreateAccount = navigateToRoute { _, _ -> PriceTrackRoute.CreateAccount.route }

            loginResultSuccess = navigateToRoute { _, _ -> PriceTrackRoute.ProductList.route }
        }
    }

    productListPane(navController, route = PriceTrackRoute.ProductList.route) {
        reducer = ProductListReducer

        sideEffects {
            addNewProduct = navigateToRoute { _, _ -> PriceTrackRoute.AddProduct.route }

            productSelected =
                navigateToRoute<ProductListUiState, ProductListIntent, ProductListIntent.ProductSelected> { _, intent ->
                    PriceTrackRoute.ProductDetail(productId = intent.productId)
                }

            navigateToSearch = navigateToRoute { _, _ -> PriceTrackRoute.ProductSearch.route }

            navigateToSupermarketList = navigateToRoute { _, _ -> PriceTrackRoute.SupermarketList.route }
        }
    }

    productSearchPane(navController, route = PriceTrackRoute.ProductSearch.route) {
        reducer = ProductSearchReducer

        sideEffects {
            productSelected =
                navigateToRoute<ProductSearchUiState, ProductSearchIntent, ProductSearchIntent.ProductSelected> {
                        _,
                        intent
                    ->
                    PriceTrackRoute.ProductDetail(productId = intent.productId)
                }

            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    productDetailPane(navController, route = PriceTrackRoute.ProductDetail.route) {
        initialState = ProductDetailUiState(isLoading = true)

        reducer = ProductDetailReducer

        sideEffects {
            addPrice = navigateToRoute { state, _ ->
                PriceTrackRoute.AddPrice(productId = state.productId)
            }

            editPrice = navigateToRoute { state, intent ->
                val priceId = (intent as ProductDetailIntent.EditPrice).priceId

                PriceTrackRoute.EditPrice(productId = state.productId, priceId = priceId)
            }

            editProduct = navigateToRoute { state, _ ->
                PriceTrackRoute.EditProduct(productId = state.productId)
            }

            deleteProductResultSuccess = navigateToEvent { _, intent ->
                if (intent !is ProductDetailIntent.DeleteProductResult.Success) error("Invalid intent $intent")

                NavigationEvent.PopBackWithResult(
                    key = ProductListSavedState::class.qualifiedName!!,
                    result = ProductListSavedState.ProductDeleted(productId = intent.productId)
                )
            }

            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    productFormPane(navController, route = PriceTrackRoute.AddProduct.route) {
        reducer = ProductFormReducer

        sideEffects {
            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)

            saveChangesResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    productFormPane(navController, route = PriceTrackRoute.EditProduct.route) {
        reducer = ProductFormReducer

        sideEffects {
            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)

            saveChangesResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    supermarketListPane(navController, route = PriceTrackRoute.SupermarketList.route) {
        reducer = SupermarketListReducer

        sideEffects {
            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)

            addSupermarketClicked = navigateToRoute { _, _ -> PriceTrackRoute.AddSupermarket.route }

            supermarketClicked =
                navigateToEvent<
                    SupermarketListUiState,
                    SupermarketListIntent,
                    SupermarketListIntent.SupermarketClicked
                    > {
                        state,
                        intent
                    ->
                    val supermarketId = intent.supermarketId

                    if (state.isSelectionMode) {
                        val supermarket = state.supermarkets.find { it.id == supermarketId }
                        NavigationEvent.PopBackWithResult(
                            key = PriceFormSavedState::class.qualifiedName!!,
                            result = PriceFormSavedState.SupermarketSelected(
                                supermarketId = supermarketId,
                                supermarketName = supermarket?.name.orEmpty(),
                                supermarketLogoUri = supermarket?.logoUri
                            )
                        )
                    } else {
                        NavigationEvent.To(route = PriceTrackRoute.SupermarketDetail(supermarketId = supermarketId))
                    }
                }
        }
    }

    supermarketDetailPane(navController, route = PriceTrackRoute.SupermarketDetail.route) {
        initialState = SupermarketDetailUiState(isLoading = true)

        reducer = SupermarketDetailReducer

        sideEffects {
            editSupermarket = navigateToRoute { state, _ ->
                PriceTrackRoute.EditSupermarket(supermarketId = state.supermarketId)
            }

            deleteSupermarketResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)

            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    supermarketFormPane(navController, route = PriceTrackRoute.AddSupermarket.route) {
        reducer = SupermarketFormReducer

        sideEffects {
            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)

            saveChangesResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    supermarketFormPane(navController, route = PriceTrackRoute.EditSupermarket.route) {
        reducer = SupermarketFormReducer

        sideEffects {
            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)

            saveChangesResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)
        }
    }

    priceFormPane(navController, route = PriceTrackRoute.AddPrice.route) {
        reducer = PriceFormReducer

        sideEffects {
            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)

            saveChangesResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)

            selectSupermarket = navigateToRoute { _, _ ->
                PriceTrackRoute.SupermarketList(isSelectionMode = true)
            }
        }
    }

    priceFormPane(navController, route = PriceTrackRoute.EditPrice.route) {
        reducer = PriceFormReducer

        sideEffects {
            navigateBack = navigateToEvent(event = NavigationEvent.PopBack)

            saveChangesResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)

            deletePriceResultSuccess = navigateToEvent(event = NavigationEvent.PopBack)

            selectSupermarket = navigateToRoute { _, _ ->
                PriceTrackRoute.SupermarketList(isSelectionMode = true)
            }
        }
    }
}
