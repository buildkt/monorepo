plugins {
    alias(libs.plugins.convention.kmp.feature)
}

kotlin {
    android {
        namespace = "com.buildkt.pricetrack.feature.supermarketlist"
    }
}

compose.resources {
    packageOfResClass = "com.buildkt.pricetrack.feature.supermarketlist.resources"
    publicResClass = false
}
