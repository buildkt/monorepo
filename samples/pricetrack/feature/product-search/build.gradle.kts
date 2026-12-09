plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "com.buildkt.pricetrack.feature.productsearch"
}

dependencies {
    testImplementation(libs.androidx.paging.testing)
}
