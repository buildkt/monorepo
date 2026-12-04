package com.buildkt.pricetrack.feature.productlist

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
sealed interface ProductListSavedState : Parcelable {

    @Parcelize
    data class ProductDeleted(val productId: String) : ProductListSavedState
}
