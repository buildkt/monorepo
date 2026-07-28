package com.buildkt.pricetrack.feature.productlist

import kotlinx.parcelize.Parcelize
import android.os.Parcelable

@Parcelize
sealed interface ProductListSavedState: Parcelable {

    @Parcelize
    data class ProductDeleted(val productId: String) : ProductListSavedState
}
