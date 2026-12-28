package com.buildkt.pricetrack.data.remote

import com.buildkt.pricetrack.api.ApiRoutes

/** Where the PriceTrack API runs ([baseUrl] ends with `/`), for URLs the app builds itself, such as images. */
data class ApiEndpoint(val baseUrl: String) {

    /** The URL of an uploaded image, from the path the upload returned. Loading it needs no token. */
    fun imageUrl(imagePath: String): String = baseUrl.removeSuffix("/") + ApiRoutes.Images.download(imagePath)
}
