plugins {
    alias(libs.plugins.convention.android.feature)
    alias(libs.plugins.kotlin.parcelize)
}

android {
    namespace = "com.buildkt.pricetrack.feature.productlist"
}

dependencies {
    testImplementation(libs.androidx.paging.testing)
}
