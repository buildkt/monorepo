package com.buildkt.pricetrack.feature.productlist

import com.buildkt.mvi.MviReducer
import com.buildkt.mvi.Reducer

@MviReducer
val ProductListReducer: Reducer<ProductListUiState, ProductListIntent> = Reducer { state, intent ->
    when (intent) {
        is ProductListIntent.PromptForRestoreDeletedProduct -> state.copy(
            deletedProductSnackbar = ProductSnackbarUiState(
                productId = intent.productId,
                SnackbarUiState(
                    messageRes = R.string.pricetrack_product_list_product_deleted_snackbar_message,
                    actionLabelRes = R.string.pricetrack_product_list_product_deleted_snackbar_undo_action,
                ),
            )
        )

        is ProductListIntent.RestoreDeletedProductAccepted -> state.copy(
            deletedProductSnackbar = state.deletedProductSnackbar?.copy(snackbarUiState = null),
            errorOnRestoringDeletedProductSnackbar = state.errorOnRestoringDeletedProductSnackbar?.copy(
                snackbarUiState = null
            ),
        )

        is ProductListIntent.RestoreDeletedProductRejected -> state.copy(
            deletedProductSnackbar = null,
            errorOnRestoringDeletedProductSnackbar = null,
        )

        is ProductListIntent.RestoreDeletedProductResult.Success -> state.copy(
            deletedProductSnackbar = null,
        )

        is ProductListIntent.RestoreDeletedProductResult.Failure -> state.copy(
            deletedProductSnackbar = null,
            errorOnRestoringDeletedProductSnackbar = ProductSnackbarUiState(
                productId = intent.productId,
                SnackbarUiState(
                    messageRes = R.string.pricetrack_product_list_restore_product_error_snackbar_message,
                    actionLabelRes = R.string.pricetrack_product_list_restore_product_error_snackbar_retry_action,
                ),
            )
        )

        is ProductListIntent.AddNewProduct,
        is ProductListIntent.HandleSavedState,
        is ProductListIntent.ProductSelected,
        is ProductListIntent.NavigateToSearch,
        is ProductListIntent.NavigateToSupermarketList -> state
    }
}
