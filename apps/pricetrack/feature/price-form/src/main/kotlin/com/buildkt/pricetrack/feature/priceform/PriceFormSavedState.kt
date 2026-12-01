package com.buildkt.pricetrack.feature.priceform

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
sealed interface PriceFormSavedState : Parcelable {

    @Parcelize
    data class SupermarketSelected(
        val supermarketId: String,
        val supermarketName: String,
        val supermarketLogoUri: String?
    ) : PriceFormSavedState
}
