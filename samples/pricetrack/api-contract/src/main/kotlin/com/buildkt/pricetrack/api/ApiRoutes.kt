package com.buildkt.pricetrack.api

/**
 * Every path of the PriceTrack API, shared by the server (route definitions) and the Android client (requests), so
 * the two can't drift. Paths with an id have a function for the client and a `*_PATTERN` for the server.
 */
object ApiRoutes {
    private const val V1 = "/api/v1"

    object Auth {
        /** What every path here starts with; none of them needs an access token. */
        const val ALL = "$V1/auth/"

        const val SIGN_UP = "$V1/auth/signup"
        const val LOG_IN = "$V1/auth/login"
        const val REFRESH = "$V1/auth/refresh"
        const val LOG_OUT = "$V1/auth/logout"
        const val GOOGLE = "$V1/auth/google"
        const val VERIFY_EMAIL = "$V1/auth/email/verify"
        const val RESEND_VERIFICATION = "$V1/auth/email/verify/resend"
        const val FORGOT_PASSWORD = "$V1/auth/password/forgot"
        const val RESET_PASSWORD = "$V1/auth/password/reset"
    }

    object Products {
        const val ALL = "$V1/products"
        const val BY_ID_PATTERN = "$ALL/{id}"
        fun byId(id: String) = "$ALL/$id"

        /** Query parameters of [ALL]. */
        const val OFFSET = "offset"
        const val LIMIT = "limit"
        const val QUERY = "query"
        const val BRAND = "brand"
        const val MAX_LIMIT = 100
    }

    object Prices {
        const val ALL = "$V1/prices"
        const val BY_ID_PATTERN = "$ALL/{id}"
        fun byId(id: String) = "$ALL/$id"

        /** Query parameter of [ALL]: only the prices of this product. */
        const val PRODUCT_ID = "productId"
    }

    object Supermarkets {
        const val ALL = "$V1/supermarkets"
        const val BY_ID_PATTERN = "$ALL/{id}"
        fun byId(id: String) = "$ALL/$id"
    }

    object Images {
        const val ALL = "$V1/images"

        /** `PUT`: upload the image of a product (the product may not exist yet). */
        const val PRODUCT_UPLOAD_PATTERN = "$ALL/products/{productId}"
        fun productUpload(productId: String) = "$ALL/products/$productId"

        /** `GET`, public: an uploaded image by the path the upload returned. */
        const val DOWNLOAD_PATTERN = "$ALL/{path...}"
        fun download(path: String) = "$ALL/$path"

        const val MAX_BYTES = 5 * 1024 * 1024
    }

    /** Offline sync: push the device's edits, then pull what changed. */
    object Sync {
        const val CHANGES = "$V1/sync/changes"
        const val PUSH = "$V1/sync/push"

        /** Query parameters of [CHANGES]: the last `nextCursor` (none the first time) and the page size. */
        const val SINCE = "since"
        const val LIMIT = "limit"
        const val MAX_LIMIT = 500

        /** Per push. */
        const val MAX_OPERATIONS = 200
    }

    /** The links in emails (`?token=`), which open the app. */
    object Links {
        const val VERIFY_EMAIL = "/verify"
        const val RESET_PASSWORD = "/reset"
        const val TOKEN = "token"
    }

    const val HEALTH = "/health"
    const val READY = "/ready"
}
